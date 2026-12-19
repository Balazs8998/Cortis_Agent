package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.contract.ProviderToolCallResponse;

import java.util.Map;

public record LlmToolCallResponse(
        String type,
        Integer index,
        String name,
        Map<String, Object> arguments

) implements  ProviderToolCallResponse {
     public static LlmToolCallResponse fromProviderToolCall(ProviderToolCallResponse toolCall){
         return new LlmToolCallResponse(
                 toolCall.type(),
                 toolCall.index(),
                 toolCall.name(),
                 toolCall.arguments()
         );
     }
}
