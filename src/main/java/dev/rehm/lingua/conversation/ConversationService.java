package dev.rehm.lingua.conversation;

import dev.rehm.lingua.conversation.model.LlmMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Component
public class ConversationService {

    private final ConversationMemory memory;


    public ConversationService(ConversationMemory memory) {
        this.memory = memory;
    }


    public String openNewChat(){
        ConversationMessage conversationMessage = new ConversationMessage();
        memory.addNewChat(conversationMessage);
        return conversationMessage.getUuid().toString();
    }

    public void messageSave(UUID uuid, List<LlmMessage> messageDtoList){
        memory.addMessageToChat(uuid,messageDtoList);
    }

    public List<LlmMessage> getMessageList(UUID uuid){
        return memory.getMessageList(uuid);
    }

    public <T> T executeSerialized(
            UUID uuid,
            Supplier<T> action
    ) {
        return memory
                .getConversation(uuid)
                .executeSerialized(action);
    }

    public void soutMessageList(List<LlmMessage> messageDtos) {
        for (LlmMessage messageDto : messageDtos) {
            System.out.println(messageDto);
        }
    }
}
