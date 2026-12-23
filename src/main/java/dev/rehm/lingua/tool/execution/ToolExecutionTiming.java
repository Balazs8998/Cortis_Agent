package dev.rehm.lingua.tool.execution;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

public final class ToolExecutionTiming {

    private final double durationMs;
    private final Instant startedAt;

    public ToolExecutionTiming(
            ToolExecutionBatch toolExecutionBatch,
            int index
    ) {
        long deadline = toolExecutionBatch.getDeadlineNanos(index);

        long startNanos =
                deadline - TimeUnit.SECONDS.toNanos(5);

        long finishedNanos =
                toolExecutionBatch.getFinishedAtNanos(index);

        long endNanos = finishedNanos != 0L
                ? finishedNanos
                : Math.min(System.nanoTime(), deadline);

        this.durationMs =
                Math.max(0L, endNanos - startNanos)
                        / 1_000_000.0;

        Instant startedAt =
                toolExecutionBatch.getToolStatedAt(index);

        this.startedAt = startedAt != null
                ? startedAt
                : Instant.now();
    }

    public double getDurationMs() {
        return durationMs;
    }

    public Instant getStartedAt() {
        return startedAt;
    }
}