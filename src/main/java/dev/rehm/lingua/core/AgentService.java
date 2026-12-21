package dev.rehm.lingua.core;

import dev.rehm.lingua.common.exception.classes.AgentEmptyFinalResponseException;
import dev.rehm.lingua.common.exception.classes.AgentUnexpectedFinalToolCallsException;
import dev.rehm.lingua.context.AgentExecutionContext;
import dev.rehm.lingua.controller.dto.AgentChatRequest;
import dev.rehm.lingua.conversation.ConversationService;
import dev.rehm.lingua.core.contract.LlmProvider;
import dev.rehm.lingua.core.dto.LlmMessage;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.execution.AgentExecutionResult;
import dev.rehm.lingua.core.execution.AgentResponseIssue;
import dev.rehm.lingua.core.execution.AgentTerminationReason;
import dev.rehm.lingua.llm.LlmProfileService;
import dev.rehm.lingua.llm.factory.MessageFactory;
import dev.rehm.lingua.llm.factory.RequestFactory;
import dev.rehm.lingua.tool.execution.ToolExecutionResult;
import dev.rehm.lingua.tool.execution.ToolExecutionStatus;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class AgentService {

    private final LlmProvider llmProvider;
    private final ConversationService conversationService;
    private final LlmProfileService llmProfileService;
    private final RequestFactory requestFactory;

    public AgentService(
            LlmProvider llmProvider,
            ConversationService conversationService,
            LlmProfileService llmProfileService,
            RequestFactory requestFactory
    ) {
        this.llmProvider = llmProvider;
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

        executeAgentIteration(context);

        while (hasToolCalling(context.getResponse())) {

            if (context.getAgentExecutionBudget().isIterationLimitReached()) {
                AgentTerminationReason reason =
                        AgentTerminationReason.ITERATION_LIMIT_REACHED;

                return finishAfterLimit(reason, context);
            }

        }

        return  createExecutionResult(
                AgentTerminationReason.COMPLETED,
                context
        );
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
                new AgentExecutionBudget(2),
                llmProfileService.createLlmProfiles(
                        request.model(),
                        request.think()
                )
        );
    }

    private void executeAgentIteration(AgentExecutionContext context) {

        LlmRequest llmRequest = requestFactory.createRequestWithoutTool(
                context.getAllMessages(),
                context.getLlmProfiles().agentProfile()
        );

        context.getAgentExecutionBudget().decrementRemainingIterations();

        LlmResponse llmResponse = llmProvider.sendRequest(llmRequest);

        if (!hasContent(llmResponse)) {
            llmResponse = retryEmptyResponse(context);
        }

        context.setResponse(llmResponse);
    }

    private LlmResponse retryEmptyResponse(AgentExecutionContext context) {

        List<LlmMessage> messages = context.getAllMessages();

        messages.add(MessageFactory.createSystemMessage(
                "Your previous response was empty. Provide a non-empty," +
                        " direct answer to the user's request using the available conversation context."
        ));

        LlmResponse response = llmProvider.sendRequest(
                requestFactory.createRequestWithoutTool(
                        messages,
                        context.getLlmProfiles().agentProfile()
                )
        );

        if (!hasContent(response)) {
            throw new AgentEmptyFinalResponseException(
                    "retryEmptyResponse",
                    "response.message.content",
                    response.message().content()
            );
        }

        return response;
    }

    private AgentExecutionResult finishAfterLimit(
            AgentTerminationReason reason,
            AgentExecutionContext context
    ) {

        String message = reason == AgentTerminationReason.ITERATION_LIMIT_REACHED
                ? "Agent iteration limit reached. "
                : "Agent tool limit reached. ";

        LlmMessage errorMessage = MessageFactory.createSystemMessage(
                message + "Report confirmed results and identify incomplete tasks."
        );

        LlmRequest llmRequest = requestFactory.createRequestWithoutTool(
                context.getAllMessages(),
                context.getLlmProfiles().finalProfile()
        );

        llmRequest.messages().add(errorMessage);

        context.setResponse(llmProvider.sendRequest(llmRequest));
        context.addPendingMessage(context.getResponse().message());

        validateFinalResponse(context.getResponse());

        conversationService.savePendingMessages(
                context.getUuid(),
                context.getPendingMessages()
        );

        return createExecutionResult(reason, context);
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
                issues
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