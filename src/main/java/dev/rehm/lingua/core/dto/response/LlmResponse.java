package dev.rehm.lingua.core.dto.response;


import dev.rehm.lingua.core.contract.ProviderResponse;
import dev.rehm.lingua.core.dto.LlmConversation;


public record LlmResponse(
        String model,
        LlmConversation message,
        boolean done,
        String doneReason,
        Integer evalCount,
        Long promptEvalCount,
        Long evalDuration
) {
    public static LlmResponse fromProviderResponse(ProviderResponse response) {
         return new LlmResponse(
                 response.model(),
                 LlmConversation.fromProviderConversation(response.message()),
                 response.done(),
                 response.doneReason(),
                 response.evalCount(),
                 response.promptEvalCount(),
                 response.evalDuration()
         );
    }
}
