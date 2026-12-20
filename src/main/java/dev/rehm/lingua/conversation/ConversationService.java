package dev.rehm.lingua.conversation;
import dev.rehm.lingua.core.dto.LlmMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class ConversationService {

    private final ConversationMemory conversationMemory;


    public ConversationService(ConversationMemory conversationMemory) {
        this.conversationMemory = conversationMemory;
    }


    public UUID openNewConversation(){
        ConversationMessage conversationMessage = new ConversationMessage();
        conversationMemory.addNewConversation(conversationMessage);
        return conversationMessage.getUuid();
    }

    public void saveConversationMessages(UUID uuid, List<LlmMessage> messageDtoList){
        conversationMemory.addMessagesToConversation(uuid,messageDtoList);
    }

    public List<LlmMessage> getConversationMessages(UUID uuid){
        return conversationMemory.getMessagesFromConversation(uuid);
    }

    public <T> T executeSerialized(
            UUID uuid,
            Supplier<T> action
    ) {
        return conversationMemory
                .getConversation(uuid)
                .executeSerialized(action);
    }



}


