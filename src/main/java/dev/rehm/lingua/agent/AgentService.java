package dev.rehm.lingua.agent;

import dev.rehm.lingua.agent.context.AgentExecutionContext;
import dev.rehm.lingua.agent.inspection.AgentExecutionResult;
import dev.rehm.lingua.agent.inspection.AgentResponseIssue;
import dev.rehm.lingua.agent.inspection.AgentTerminationReason;
import dev.rehm.lingua.common.exception.classes.*;
import dev.rehm.lingua.conversation.ConversationService;
import dev.rehm.lingua.conversation.model.LlmMessage;
import dev.rehm.lingua.conversation.model.LlmRequest;
import dev.rehm.lingua.conversation.model.LlmResponse;
import dev.rehm.lingua.conversation.model.interfaces.ClientResponse;
import dev.rehm.lingua.llm.LlmProfileService;
import dev.rehm.lingua.llm.LlmProfiles;
import dev.rehm.lingua.chat.dto.ChatRequest;
import dev.rehm.lingua.agent.message.MessageFactory;
import dev.rehm.lingua.llm.ollama.RequestFactory;
import dev.rehm.lingua.llm.ollama.OllamaService;
import dev.rehm.lingua.tool.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class AgentService {

    private final ToolExecutorService executorService;
    private final OllamaService ollamaService;

    private final RequestFactory requestFactory;
    private final ConversationService conversationService;
    private final LlmProfileService llmProfileService;
    private final Logger logger = LoggerFactory.getLogger(AgentService.class);


    public AgentService(ToolExecutorService executorService, OllamaService ollamaService, RequestFactory requestFactory, ConversationService conversationService, LlmProfileService llmProfileService) {

        this.executorService = executorService;
        this.ollamaService = ollamaService;
        this.requestFactory = requestFactory;

        this.conversationService = conversationService;
        this.llmProfileService = llmProfileService;

    }

    public AgentExecutionResult executeAgentLoop(
            ChatRequest request
    ) {

        logLock("WAITING", request.conversationId());
        logger.atDebug().log("Executing agent loop for conversation {}", request.conversationId());

        return conversationService.executeSerialized(
                request.conversationId(),
                () -> {
                    logLock("ACQUIRED", request.conversationId());

                    try {
                        return runAgentLoop(request);

                    } finally {
                        logLock("FINISHED", request.conversationId());
                        logger.atDebug().log("Finished agent loop for conversation {}", request.conversationId());
                    }
                }
        );
    }

    private AgentExecutionResult runAgentLoop(
            ChatRequest request
    ) {
        AgentExecutionContext context =
                new AgentExecutionContext(request, choiceLlm(request));
        context.setCommittedHistory(conversationService.getMessageList(context.getUuid()));


        logIterationBudget(context);

        while (context.getHasToolCalling()) {


            if (context.getAgentExecutionBudget().getRemainingIterations() <= 0) {
                AgentTerminationReason reason = AgentTerminationReason.ITERATION_LIMIT_REACHED;
                return finishAfterLimit(reason, context);
            }

            executeAgentIteration(context);


            if (context.getHasToolCalling()) {

                int toolCallLimit = context.getAgentExecutionBudget().getRemainingToolCall();
                int toolCallsNumber = context.getResponse().message().toolCalls().size();

                context.addToolResults(executorService.toolCallingProcess(context));


                for (ToolExecutionResult toolExecutionResult : context.getResults()) {

                    if (toolCallsNumber > toolCallLimit) {
                        AgentTerminationReason reason = AgentTerminationReason.TOOL_LIMIT_REACHED;
                        return finishAfterLimit(reason, context);
                    }
                }
            }
        }


        conversationService.messageSave(context.getUuid(), context.getPendingMessages());
        conversationService.soutMessageList(conversationService.getMessageList(context.getUuid()));
        logIterationBudget(context);


        if ("length".equalsIgnoreCase(context.getResponse().doneReason())) {

            return createExecutionResult(AgentTerminationReason.FAILED, context);
        }
        return createExecutionResult(AgentTerminationReason.COMPLETED, context);
    }


    private LlmProfiles choiceLlm(ChatRequest request) {
        String model = request.model();

        if (model == null || model.isBlank()) {
            model = "qwen3.5:4b";
        }

        boolean think = request.think() == null || request.think();

        return llmProfileService.createLlmProfiles(model, think);
    }


    private void retryEmptyFinalResponse(AgentExecutionContext context) {


        if (!hasToolCalling(context.getResponse())
                && (context.getResponse().message().content() == null
                || context.getResponse().message().content().isBlank())) {

            logger.info("Empty final response. Retrying without tools.");

            LlmRequest llmRequest =
                    requestFactory.createBaseRequest(context.getMessagesForLlm(), context.getLlmProfiles().finalProfile());

            context.setResponse(agentMessage(llmRequest));

            validateFinalResponse(context);
        }

    }

    private void executeAgentIteration(AgentExecutionContext context) {
        LlmRequest llmRequest =
                requestFactory.createRequestWithTool(context.getMessagesForLlm(), context.getLlmProfiles().agentProfile());

        context.getAgentExecutionBudget().loopStep();

        context.setResponse(agentMessage(llmRequest));

        retryEmptyFinalResponse(context);

        context.addPendingMessage(LlmMessage.fromClientMessage(context.getResponse().message()));
        context.setHasToolCalling(hasToolCalling(context.getResponse()));
    }

    private void clientResponseValidation(ClientResponse response){
        if (response == null) {
            throw new UnexpectedNullValueException(
                    "OllamaResponse",
                    "response",
                    null,
                    "Ollama returned a null response.",
                    "OLLAMA_RESPONSE_NULL"
            );
        }

        if (response.message() == null) {
            throw new UnexpectedNullValueException(
                    "OllamaResponse",
                    "message",
                    null,
                    "Ollama response does not contain a message.",
                    "OLLAMA_MESSAGE_NULL"
            );
        }

        if (!response.done()) {
            throw new AgentProcessFailedException(
                    "addMessage",
                    "boolean done",
                    false
            );

        }

        if (!"assistant".equals(response.message().role())) {
            throw new AgentInvalidMessageRoleException(
                    "agentMessage", "role", response.message().role()
            );
        }


        System.out.printf(
                "OLLAMA DEBUG | done=%s | reason=%s | eval=%s | content='%s' | toolCalls=%s%n",
                response.done(),
                response.doneReason(),
                response.evalCount(),
                response.message().content(),
                response.message().toolCalls()
        );

    }

    private ClientResponse sendLlmRequest(LlmRequest request){

        return  ollamaService.sendRequest(request);
    }


    private LlmResponse agentMessage(LlmRequest request) {


        ClientResponse response = sendLlmRequest(request);

        clientResponseValidation(response);

        LlmResponse llmResponse = LlmResponse.fromClientResponse(response);


        return llmResponse;

    }

    private AgentExecutionResult finishAfterLimit(AgentTerminationReason reason,
                                                  AgentExecutionContext context) {

        String message = reason == AgentTerminationReason.ITERATION_LIMIT_REACHED
                ? "Agent iteration limit reached. "
                : "Agent tool limit reached. ";

        LlmMessage errorMessage = MessageFactory.createSystemMessageDto(
                message + "Report confirmed results and identify incomplete tasks."
        );

        LlmRequest llmRequest = requestFactory.createBaseRequest(context.getMessagesForLlm(), context.getLlmProfiles().finalProfile());

        llmRequest.messages().add(LlmMessage.fromClientMessage(errorMessage));

        context.setResponse(agentMessage(llmRequest));


        context.addPendingMessage(LlmMessage.fromClientMessage(context.getResponse().message()));

        validateFinalResponse(context);

        conversationService.messageSave(context.getUuid(), context.getPendingMessages());

        conversationService.soutMessageList(conversationService.getMessageList(context.getUuid()));
        logIterationBudget(context);


        return createExecutionResult(reason, context);
    }

    private void validateFinalResponse(AgentExecutionContext context) {

        LlmResponse response = context.getResponse();

        if (hasToolCalling(response)) {
            throw new AgentUnexpectedFinalToolCallsException(
                    "finishAfterLimit",
                    "toolCalls",
                    response.message().toolCalls().size()
            );
        }

        String content = response.message().content();

        if (content == null || content.isBlank()) {
            throw new AgentEmptyFinalResponseException(
                    "finishAfterLimit",
                    "content",
                    content
            );
        }

    }

    private AgentExecutionResult createExecutionResult(AgentTerminationReason agentTerminationReason, AgentExecutionContext context) {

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

        if (context.getResponse().message().content() == null
                || context.getResponse().message().content().isBlank()) {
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


    private @NotNull boolean hasToolCalling(LlmResponse response) {
        if (response.message().toolCalls() == null) {
            return false;
        }
        return !response.message().toolCalls().isEmpty();
    }

    private void logLock(String status, UUID uuid) {
        System.out.printf(
                "%s | UUID: %s | Thread: %d | Time: %s%n",
                status,
                uuid,
                Thread.currentThread().threadId(),
                Instant.now()
        );
    }

    private void logIterationBudget(AgentExecutionContext context) {
        context.getAgentExecutionBudget().printLoopLimits();

    }

}
