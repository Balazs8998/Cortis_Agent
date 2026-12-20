package dev.rehm.lingua.core.dto.response;


import dev.rehm.lingua.core.contract.ProviderResponse;
import dev.rehm.lingua.core.dto.LlmMessage;


public record LlmResponse(
        String model,
        LlmMessage message,
        boolean done,
        String doneReason,
        Integer evalCount,
        Long promptEvalCount,
        Long evalDuration
) {
    public static LlmResponse fromProviderResponse(ProviderResponse response) {
         return new LlmResponse(
                 response.model(),
                 LlmMessage.fromProviderConversation(response.message()),
                 response.done(),
                 response.doneReason(),
                 response.evalCount(),
                 response.promptEvalCount(),
                 response.evalDuration()
         );
    }
}
