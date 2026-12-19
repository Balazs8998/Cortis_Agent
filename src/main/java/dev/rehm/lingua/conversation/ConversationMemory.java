package dev.rehm.lingua.conversation;

import dev.rehm.lingua.common.exception.classes.ConversationNotFoundException;
import dev.rehm.lingua.core.dto.LlmConversation;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationMemory {

    private final Map<UUID, ConversationMessage> conversationStore;

    public ConversationMemory() {
        this.conversationStore = new ConcurrentHashMap<>();
    }

    public ConversationMessage getConversation(UUID uuid) {
        ConversationMessage conversation = conversationStore.get(uuid);

        if (conversation == null) {
            throw new ConversationNotFoundException(
                    "getConversation",
                    "conversationId",
                    uuid
            );
        }
        return conversation;
    }

    public void addNewConversation(ConversationMessage message){
        conversationStore.put(message.getUuid(),message);
    }

    public void addMessageToConversation(UUID uuid, List<LlmConversation> messages) {
        getConversation(uuid).addMessages(messages);
    }

    public List<LlmConversation> getMessagesFromConversation(UUID uuid) {
        return getConversation(uuid).getMessages();
    }

    public int getMapSize(){
        return this.conversationStore.size();
    }

}
