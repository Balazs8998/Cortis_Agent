package dev.rehm.lingua.core.context;

import dev.rehm.lingua.core.dto.item.LlmMessage;

import java.util.ArrayList;
import java.util.List;

public class AgentConversationContext {

    private final List<LlmMessage> pendingMessages =
            new ArrayList<>();
    private final List<LlmMessage> committedHistory =
            new ArrayList<>();

    public AgentConversationContext(List<LlmMessage> messageHistory) {
        this.committedHistory.addAll(messageHistory);
    }

    public List<LlmMessage> getAllMessages() {

        List<LlmMessage> messagesForLlm =
                new ArrayList<>(committedHistory);

        messagesForLlm.addAll(pendingMessages);

        return messagesForLlm;
    }

    public void addPendingMessage(LlmMessage message) {
        pendingMessages.add(message);
    }

    public List<LlmMessage> getPendingMessages() {
        return List.copyOf(pendingMessages);
    }

}