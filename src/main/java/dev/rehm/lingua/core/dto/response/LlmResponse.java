package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.LlmMessage;

public record LlmResponse(
        String id,
        String model,
        LlmMessage message,
        boolean done,
        String doneReason,
         LlmUsage usage,
        LlmTiming timing

) {

}
