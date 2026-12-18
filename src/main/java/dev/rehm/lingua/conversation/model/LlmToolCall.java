package dev.rehm.lingua.conversation.model;

import dev.rehm.lingua.conversation.model.interfaces.ClientToolCall;

import java.util.Map;

public record LlmToolCall(
        String type,
        Integer index,
        String name,
        Map<String, Object> arguments
) implements ConversationItem, ClientToolCall {

    public static  LlmToolCall fromClientToolCall(ClientToolCall clientToolCall){
         if (clientToolCall == null) {
            return null;
        }
        return new LlmToolCall(
                clientToolCall.type(),
                clientToolCall.index(),
                clientToolCall.name(),
                clientToolCall.arguments()
        );
    }

}
