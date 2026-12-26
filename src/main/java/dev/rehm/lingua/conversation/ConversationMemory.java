package dev.rehm.lingua.conversation;

import dev.rehm.lingua.common.exception.classes.ConversationNotFoundException;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationMemory {

    private final Map<UUID, Conversation> conversationStore;

    public ConversationMemory() {
        this.conversationStore = new ConcurrentHashMap<>();
    }

    public Conversation getConversation(UUID uuid) {
        Conversation conversation = conversationStore.get(uuid);

        if (conversation == null) {
            throw new ConversationNotFoundException(
                    "getConversation",
                    "conversationId",
                    uuid
            );
        }
        return conversation;
    }

    public void addNewConversation(Conversation message){
        conversationStore.put(message.getUuid(),message);
    }

    public void addMessagesToConversation(UUID uuid, List<LlmMessage> messages) {
        getConversation(uuid).addMessages(messages);
    }

    public List<LlmMessage> getMessagesFromConversation(UUID uuid) {
        return getConversation(uuid).getMessages();
    }

    public int getConversationCount(){
        return this.conversationStore.size();
    }

}
