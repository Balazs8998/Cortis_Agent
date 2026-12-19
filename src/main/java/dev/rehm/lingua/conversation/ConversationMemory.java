package dev.rehm.lingua.conversation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ConversationMemory {

    private final Map<UUID, ConversationMessage> conversationStore;

    public ConversationMemory(Map<UUID, ConversationMessage> conversationStore) {
        this.conversationStore = new HashMap<>();
    }


}
