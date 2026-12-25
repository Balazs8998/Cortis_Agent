package dev.rehm.lingua.llm.telemetry;

import java.time.Instant;


public record LlmTelemetryCall(
        LlmTelemetryKind kind,
        String provider,
        String model,
        LlmTelemetryStatus status,
        String doneReason,
        Instant startedAt,
        Integer inputTokens,
        Integer outputTokens,
        Long promptEvalDurationMs,
        Long generationDurationMs,
        Long localDurationMs,
        Long loadDurationMs,
        Long totalDurationMs,
        LlmTelemetryCost cost

) {
}
