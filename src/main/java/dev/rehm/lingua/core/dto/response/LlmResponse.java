package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.LlmMessage;

public record LlmResponse(
        String model,
        LlmMessage message,
        boolean done,
        String doneReason,
        Long inputTokens,
        Long outputTokens,
        Long promptEvalDurationMs,
        Long generationDurationMs,
        Long loadDurationMs,
        Long totalDurationMs
) {

}
