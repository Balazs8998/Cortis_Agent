package dev.rehm.lingua.core;

import dev.rehm.lingua.common.exception.classes.AgentEmptyFinalResponseException;
import dev.rehm.lingua.common.exception.classes.AgentEmptyResponseException;
import dev.rehm.lingua.common.exception.classes.AgentUnexpectedFinalToolCallsException;
import dev.rehm.lingua.core.context.AgentExecutionContext;
import dev.rehm.lingua.controller.dto.AgentChatRequest;
import dev.rehm.lingua.conversation.ConversationService;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.execution.AgentExecutionBudget;
import dev.rehm.lingua.core.execution.AgentExecutionResult;
import dev.rehm.lingua.core.execution.AgentResponseIssue;
import dev.rehm.lingua.core.execution.AgentTerminationReason;
import dev.rehm.lingua.core.provider.LlmProvider;
import dev.rehm.lingua.core.provider.config.LlmProviderName;
import dev.rehm.lingua.llm.profile.LlmProfileService;
import dev.rehm.lingua.llm.factory.MessageFactory;
import dev.rehm.lingua.llm.factory.RequestFactory;
import dev.rehm.lingua.llm.telemetry.*;
import dev.rehm.lingua.tool.ToolExecutorService;
import dev.rehm.lingua.tool.execution.ToolExecutionResult;
import dev.rehm.lingua.tool.execution.ToolExecutionStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class AgentService {

    private final Map<LlmProviderName, LlmProvider> providers;
    private final ToolExecutorService toolExecutorService;
    private final ConversationService conversationService;
    private final LlmProfileService llmProfileService;
    private final RequestFactory requestFactory;

    public AgentService(
            List<LlmProvider> llmProviders, ToolExecutorService toolExecutorService,
            ConversationService conversationService,
            LlmProfileService llmProfileService,
            RequestFactory requestFactory
    ) {
        this.providers = new EnumMap<>(LlmProviderName.class);

        for (LlmProvider provider : llmProviders) {
            providers.putIfAbsent(provider.getProviderName(), provider);
        }
        this.toolExecutorService = toolExecutorService;
        this.conversationService = conversationService;
        this.llmProfileService = llmProfileService;
        this.requestFactory = requestFactory;
    }

    public AgentExecutionResult executeAgent(AgentChatRequest request) {

        return conversationService.executeSerialized(
                request.conversationId(),
                () -> runAgent(request)
        );
    }

    private AgentExecutionResult runAgent(AgentChatRequest request) {

        AgentExecutionContext context = initializeExecutionContext(request);

        int toolIterationLimit = context.getAgentExecutionBudget().getRemainingToolCall();
        int toolCallsCount = 0;

        executeAgentIteration(context);
        context.addPendingMessage(context.getResponse().message());

        while (hasToolCalling(context.getResponse())) {

            if (context.getAgentExecutionBudget().isIterationLimitReached()) {
                AgentTerminationReason reason =
                        AgentTerminationReason.ITERATION_LIMIT_REACHED;

                return finishAfterLimit(reason, context);
            }


            if (context.getAgentExecutionBudget().getRemainingToolCall() == 0) {
                AgentTerminationReason reason =
                        AgentTerminationReason.TOOL_LIMIT_REACHED;

                return finishAfterLimit(reason, context);
            }
             toolIterationLimit = context.getAgentExecutionBudget().getRemainingToolCall();
             toolCallsCount= context.getResponse().message().toolCalls().size();

            List<ToolExecutionResult> results = toolExecutorService.toolCallingProcess(context);
            context.addToolResults(results);
            handleToolExecutionResults(context, results);

            executeAgentIteration(context);
            context.addPendingMessage(context.getResponse().message());

        }


        conversationService.savePendingMessages(
                context.getUuid(),
                context.getPendingMessages()
        );

        AgentTerminationReason reason = null;

         if(toolCallsCount > toolIterationLimit){
             reason = AgentTerminationReason.TOOL_LIMIT_REACHED;

        }else {
             reason = AgentTerminationReason.COMPLETED;
         }

        return createExecutionResult(
                reason,
                context
        );
    }

    private void handleToolExecutionResults(AgentExecutionContext context, List<ToolExecutionResult> results) {
        for (ToolExecutionResult result : results) {
            LlmMessage toolmessage = MessageFactory.createToolMessage(
                    result.toolName(),
                    result.result()
            );
            context.addPendingMessage(toolmessage);
        }
    }

    private AgentExecutionContext initializeExecutionContext(
            AgentChatRequest request
    ) {
        return new AgentExecutionContext(
                request.conversationId(),
                MessageFactory.createUserMessage(request.message()),
                conversationService.getConversationMessages(
                        request.conversationId()
                ),
                new AgentExecutionBudget(4, 2),
                llmProfileService.createLlmProfiles(
                        request.model(),
                        request.think()
                )
                 ,request.provider()
        );
    }

    private void executeAgentIteration(AgentExecutionContext context) {

        LlmRequest llmRequest = requestFactory.createRequestWithTool(
                context.getAllMessages(),
                context.getLlmProfiles().agentProfile()
        );

        context.getAgentExecutionBudget().decrementRemainingIterations();

        Instant startedAt = Instant.now();
        LlmResponse llmResponse = providers.get(LlmProviderName.valueOf(context.getProvider())).sendRequest(llmRequest);
        Instant endedAt = Instant.now();


        boolean emptyResponse = !hasContent(llmResponse)
                && !hasToolCalling(llmResponse);

        LlmTelemetryStatus status = emptyResponse
                ? LlmTelemetryStatus.EMPTY_RESPONSE
                : LlmTelemetryStatus.SUCCESS;

        LlmTelemetryCall call = buildLlmCallTelemetry(
                llmResponse,
                LlmProviderName.OLLAMA,
                startedAt,
                endedAt,
                LlmTelemetryKind.INITIAL,
                status
        );

        context.getllmTelemetry().addCall(call);

        if (emptyResponse) {
            retryEmptyResponse(context);
        } else {
            context.setResponse(llmResponse);
        }
    }

    private void retryEmptyResponse(AgentExecutionContext context) {

        List<LlmMessage> messages = context.getAllMessages();

        messages.add(MessageFactory.createSystemMessage(
                "Your previous response contained neither text content nor tool calls. " +
                        "An error may have occurred during response generation. " +
                        "Re-evaluate the user's request using the available conversation context. " +
                        "Provide a meaningful response, request the necessary tools if available, " +
                        "or do both when appropriate. Do not return an empty response."
        ));

        Instant startedAt = Instant.now();
        LlmResponse llmResponse = providers.get(LlmProviderName.valueOf(context.getProvider())).sendRequest(
                requestFactory.createRequestWithTool(
                        messages,
                        context.getLlmProfiles().agentProfile()
                )
        );
        Instant endedAt = Instant.now();

        boolean emptyResponse = !hasContent(llmResponse)
                && !hasToolCalling(llmResponse);

        LlmTelemetryStatus status = emptyResponse
                ? LlmTelemetryStatus.EMPTY_RESPONSE
                : LlmTelemetryStatus.SUCCESS;

        LlmTelemetryCall call = buildLlmCallTelemetry(
                llmResponse,
                LlmProviderName.OLLAMA,
                startedAt,
                endedAt,
                LlmTelemetryKind.RETRY,
                status
        );
        context.getllmTelemetry().addCall(call);

        if (emptyResponse) {
            throw new AgentEmptyResponseException(
                    "retryEmptyResponse",
                    "response.message",
                    llmResponse.message()
            );
        }

        context.setResponse(llmResponse);
    }

    private AgentExecutionResult finishAfterLimit(
            AgentTerminationReason reason,
            AgentExecutionContext context
    ) {

        String message = reason == AgentTerminationReason.ITERATION_LIMIT_REACHED
                ? "Agent iteration limit reached. "
                : "Agent tool limit reached. ";

        LlmMessage errorMessage = MessageFactory.createSystemMessage(
                message + """
                        Execution has ended. Provide a final response.
                        Report confirmed results and explain which tasks remain incomplete and why.
                        Respect the original user constraints.
                        Do not complete unfinished tasks by alternative means.
                        Do not fabricate results or request further tool calls.
                        """
        );

        LlmRequest llmRequest = requestFactory.createRequestWithoutTool(
                context.getAllMessages(),
                context.getLlmProfiles().finalProfile()
        );

        llmRequest.messages().add(errorMessage);

        Instant startedAt = Instant.now();
        context.setResponse(providers.get(LlmProviderName.valueOf(context.getProvider())).sendRequest(llmRequest));
        Instant endeAt = Instant.now();

        LlmTelemetryCall call = buildLlmCallTelemetry(
                context.getResponse(),
                LlmProviderName.valueOf(context.getProvider()),
                startedAt,
                endeAt,
                LlmTelemetryKind.FINALIZATION,
                LlmTelemetryStatus.SUCCESS
        );
        context.getllmTelemetry().addCall(call);

        validateFinalResponse(context.getResponse());

        context.addPendingMessage(context.getResponse().message());
        conversationService.savePendingMessages(
                context.getUuid(),
                context.getPendingMessages()
        );

        return createExecutionResult(reason, context);
    }

    private LlmTelemetryCall buildLlmCallTelemetry(LlmResponse llmResponse,
                                      LlmProviderName providerName,
                                      Instant startedAt,
                                      Instant endedAt,
                                      LlmTelemetryKind kind,
                                      LlmTelemetryStatus status
    ) {
        LlmTelemetryCost cost = new LlmTelemetryCost(
                new BigDecimal("0.00125"),
                LlmTelemetryCurrency.EUR

        );

        Long localDurationMs = Duration.between(startedAt, endedAt).toMillis();

        return new LlmTelemetryCall(
                kind,
                providerName.name(),
                llmResponse.model(),
                status,
                llmResponse.doneReason(),
                startedAt,
                llmResponse.usage().inputTokens(),
                llmResponse.usage().outputTokens(),
                llmResponse.timing() == null ? null : llmResponse.timing().promptEvalDurationMs(),
                llmResponse.timing() == null ? null : llmResponse.timing().generationDurationMs(),
                localDurationMs,
                llmResponse.timing() == null ? null : llmResponse.timing().loadDurationMs(),
                llmResponse.timing() == null ? null : llmResponse.timing().totalDurationMs(),
                cost
        );

    }

    private void validateFinalResponse(LlmResponse response) {

        if (hasToolCalling(response)) {
            throw new AgentUnexpectedFinalToolCallsException(
                    "validateFinalResponse",
                    "toolCalls",
                    response.message().toolCalls().size()
            );
        }

        String content = response.message().content();

        if (!hasContent(response)) {
            throw new AgentEmptyFinalResponseException(
                    "validateFinalResponse",
                    "content",
                    content
            );
        }
    }

    private AgentExecutionResult createExecutionResult(
            AgentTerminationReason agentTerminationReason,
            AgentExecutionContext context
    ) {

        int successful = 0;
        int failed = 0;

        int toolCalls = context.getResults().size();

        for (ToolExecutionResult toolExecutionResult : context.getResults()) {

            if (toolExecutionResult.status() == ToolExecutionStatus.SUCCESS) {
                successful += 1;
            }

            if (toolExecutionResult.status() == ToolExecutionStatus.FAILED
                    || toolExecutionResult.status() == ToolExecutionStatus.SKIPPED
                    || toolExecutionResult.status() == ToolExecutionStatus.REJECTED
                    || toolExecutionResult.status() == ToolExecutionStatus.TIMEOUT) {

                failed += 1;
            }
        }

        Set<AgentResponseIssue> issues =
                EnumSet.noneOf(AgentResponseIssue.class);

        if ("length".equals(context.getResponse().doneReason())) {
            issues.add(AgentResponseIssue.MODEL_OUTPUT_TRUNCATED);
        }

        if (!hasContent(context.getResponse())) {
            issues.add(AgentResponseIssue.MODEL_RESPONSE_EMPTY);
        }

        return new AgentExecutionResult(
                context.getResponse(),
                context.getAgentExecutionBudget().getRemainingToolCall(),
                context.getAgentExecutionBudget().getRemainingIterations(),
                context.getResults(),
                toolCalls,
                successful,
                failed,
                agentTerminationReason,
                issues,
                context.getllmTelemetry()
        );
    }

    private boolean hasContent(LlmResponse response) {

        if (response.message().content() == null) {
            return false;
        }

        return !response.message().content().isBlank();
    }

    private boolean hasToolCalling(LlmResponse response) {

        if (response.message().toolCalls() == null) {
            return false;
        }

        return !response.message().toolCalls().isEmpty();
    }
}