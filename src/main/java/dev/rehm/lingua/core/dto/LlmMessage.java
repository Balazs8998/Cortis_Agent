package dev.rehm.lingua.core.dto;

import dev.rehm.lingua.core.contract.ProviderMessage;
import dev.rehm.lingua.core.dto.response.LlmToolCallResponse;
import dev.rehm.lingua.llm.Role;

import java.util.List;

public record LlmMessage(
        String role,
        String toolName,
        String content,
        List<LlmToolCallResponse> toolCalls
) implements ProviderMessage {

    public static LlmMessage fromProviderConversation(ProviderMessage conversation){
         return new LlmMessage(
                 conversation.role().toLowerCase(),
                 conversation.toolName(),
                 conversation.content(),
                 conversation.toolCalls() == null ? null :  conversation.toolCalls().stream().map(LlmToolCallResponse::fromProviderToolCall).toList()
         );
    }
}
