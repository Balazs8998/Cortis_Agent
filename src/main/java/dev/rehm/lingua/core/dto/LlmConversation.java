package dev.rehm.lingua.core.dto;

import dev.rehm.lingua.core.contract.ProviderConversation;
import dev.rehm.lingua.core.dto.response.LlmToolCallResponse;

import java.util.List;

public record LlmConversation(
        String role,
        String toolName,
        String content,
        List<LlmToolCallResponse> toolCalls
) implements  ProviderConversation{

    public static  LlmConversation fromProviderConversation(ProviderConversation conversation){
         return new LlmConversation(
                 conversation.role(),
                 conversation.toolName(),
                 conversation.content(),
                 conversation.toolCalls() == null ? null :  conversation.toolCalls().stream().map(LlmToolCallResponse::fromProviderToolCall).toList()
         );
    }
}
