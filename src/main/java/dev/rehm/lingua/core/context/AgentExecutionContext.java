package dev.rehm.lingua.core.context;

import dev.rehm.lingua.core.execution.AgentExecutionBudget;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.provider.config.ProviderResponse;
import dev.rehm.lingua.llm.profile.LlmProfiles;
import dev.rehm.lingua.llm.telemetry.LlmTelemetry;
import dev.rehm.lingua.tool.execution.ToolExecutionResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AgentExecutionContext {

    private final UUID uuid;
    private final AgentExecutionBudget agentExecutionBudget;
    private final List<ToolExecutionResult> toolResults;
    private LlmResponse response;
    private final String  provider;
    private final LlmProfiles llmProfiles;
    private final AgentConversationContext conversationContext;
    private final LlmTelemetry llmTelemetry;


    public AgentExecutionContext(UUID uuid, LlmMessage message, List<LlmMessage> messagesHistory, AgentExecutionBudget budget,
                                 LlmProfiles llmProfiles,String provider) {

        this.uuid = uuid;
        this.provider = provider;
        this.conversationContext = new AgentConversationContext(messagesHistory);
        this.conversationContext.addPendingMessage(message);
        this.llmProfiles = llmProfiles;
        this.agentExecutionBudget = budget;
        this.toolResults = new ArrayList<>();
        this.response = null;
        this.llmTelemetry = new LlmTelemetry(false);

    }

    public String getProvider() {
        return provider;
    }

    public List<LlmMessage> getAllMessages() {
        return this.conversationContext.getAllMessages();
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

    public  LlmTelemetry getllmTelemetry() {
        return llmTelemetry;
    }

}