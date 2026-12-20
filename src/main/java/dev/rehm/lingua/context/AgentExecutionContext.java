package dev.rehm.lingua.context;

import dev.rehm.lingua.core.AgentExecutionBudget;
import dev.rehm.lingua.core.dto.LlmMessage;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.llm.LlmProfiles;
import dev.rehm.lingua.tool.execution.ToolExecutionResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AgentExecutionContext {

    private final UUID uuid;
    private final AgentExecutionBudget agentExecutionBudget;
    private final List<ToolExecutionResult> toolResults;
    private LlmResponse response;
    private final LlmProfiles llmProfiles;
    private final AgentConversationContext conversationContext;


    public AgentExecutionContext(UUID uuid, LlmMessage message, AgentExecutionBudget budget,
                                 LlmProfiles llmProfiles) {
        this.conversationContext = new AgentConversationContext();
        this.uuid = uuid;
        this.llmProfiles = llmProfiles;
        this.agentExecutionBudget = budget;
        this.toolResults = new ArrayList<>();
        this.response = null;
        this.conversationContext.addPendingMessage(message);
    }

    public List<LlmMessage> getMessagesForLlm() {
        return this.conversationContext.getMessagesForLlm();
    }

    public void initializeCommittedHistory(List<LlmMessage> messageHistory){
        this.conversationContext.initializeCommittedHistory(messageHistory);
    }

    public void addPendingMessage(LlmMessage message) {
        this.conversationContext.addPendingMessage(message);
    }

    public List<LlmMessage> getPendingMessages() {
        return conversationContext.getPendingMessages();
    }

    public void addToolResults(List<ToolExecutionResult> resultList){
        toolResults.addAll(resultList);
    }

    public UUID getUuid() {
        return uuid;
    }

    public AgentExecutionBudget getAgentExecutionBudget() {
        return agentExecutionBudget;
    }

    public List<ToolExecutionResult> getResults() {
        return List.copyOf(toolResults);
    }

    public LlmResponse getResponse() {
        return response;
    }

    public void setResponse(LlmResponse response) {
        this.response = response;
    }

    public LlmProfiles getLlmProfiles() {
        return llmProfiles;
    }


}