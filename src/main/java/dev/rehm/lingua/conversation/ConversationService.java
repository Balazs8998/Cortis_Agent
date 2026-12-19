package dev.rehm.lingua.conversation;
import dev.rehm.lingua.core.dto.LlmConversation;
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


    public String openNewConversation(){
        ConversationMessage conversationMessage = new ConversationMessage();
        conversationMemory.addNewConversation(conversationMessage);
        return conversationMessage.getUuid().toString();
    }

    public void saveConversationMessage(UUID uuid, List<LlmConversation> messageDtoList){
        conversationMemory.addMessageToConversation(uuid,messageDtoList);
    }

    public List<LlmConversation> getConversationMessageList(UUID uuid){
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


