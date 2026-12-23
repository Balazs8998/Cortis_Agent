package dev.rehm.lingua.tool.execution;

import java.time.Instant;

public record ToolExecutionTelemetry(
        Instant startedAt,
        double durationMs,
        Long startThreadId,
        boolean startIsVirtual

) {
}
