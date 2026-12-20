package dev.rehm.lingua.context;

import dev.rehm.lingua.core.dto.LlmMessage;

import java.util.ArrayList;
import java.util.List;

public class AgentConversationContext {

    private final List<LlmMessage> pendingMessages =
            new ArrayList<>();
    private final List<LlmMessage> committedHistory =
            new ArrayList<>();

    public List<LlmMessage> getMessagesForLlm() {

        List<LlmMessage> messagesForLlm =
                new ArrayList<>(committedHistory);

        messagesForLlm.addAll(pendingMessages);

        return messagesForLlm;
    }

    public void initializeCommittedHistory(List<LlmMessage> messageHistory){
        this.committedHistory.addAll(messageHistory);
    }

    public void addPendingMessage(LlmMessage message) {
        pendingMessages.add(message);
    }

    public List<LlmMessage> getPendingMessages() {
        return List.copyOf(pendingMessages);
    }

}