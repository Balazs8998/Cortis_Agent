package dev.rehm.lingua.core.dto.response;

public record LlmTiming(
        Long promptEvalDurationMs,
        Long generationDurationMs,
        Long loadDurationMs,
        Long totalDurationMs
) {
}
