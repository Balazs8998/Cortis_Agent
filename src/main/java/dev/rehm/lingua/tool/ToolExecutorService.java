package dev.rehm.lingua.tool;

import dev.rehm.lingua.core.context.AgentExecutionContext;
import dev.rehm.lingua.core.dto.response.LlmToolCallResponse;
import dev.rehm.lingua.tool.execution.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
public class ToolExecutorService {

    private final ToolRegistry toolRegistry;

    public ToolExecutorService(ToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
    }

    private List<ToolExecutionResult> toolCallingProcess(AgentExecutionContext context) {

        List<ToolExecutionResult> results =
                new ArrayList<>();

        List<LlmToolCallResponse> calls =
                context.getResponse().message().toolCalls();

        int approved =
                context.getAgentExecutionBudget().reserveBudget(calls.size());

        ToolExecutionBatch batch =
                new ToolExecutionBatch(approved);

        ExecutorService executor =
                Executors.newVirtualThreadPerTaskExecutor();

        try {
            submitToolCalls(approved, calls, executor, batch);


            for (int i = 0; i < calls.size(); i++) {

                ToolExecutionResult result;

                if (i < approved) {
                    try {

                        result = executeResult(batch, i);

                    } catch (TimeoutException e) {
                        batch.getFuture(i).cancel(true);
                        Boolean deadlineExceeded = batch.isDeadlineExceeded(i);

                        result = createErrorResult(
                                calls, batch, i,
                                ToolExecutionStatus.TIMEOUT,
                                deadlineExceeded,
                                "Tool execution timed out"
                        );

                    } catch (InterruptedException e) {
                        batch.getFutures().forEach(f -> f.cancel(true));

                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(
                                "Tool execution interrupted", e
                        );

                    } catch (ExecutionException e) {
                        Boolean deadlineExceeded = batch.isDeadlineExceeded(i);
                        result = createErrorResult(
                                calls, batch, i,
                                ToolExecutionStatus.FAILED,
                                deadlineExceeded,
                                "Tool execution failed"
                        );
                    }
                } else {
                    Boolean deadlineExceeded = null;
                    result = createRejectedResult(calls,deadlineExceeded, i);
                }
                results.add(result);

            }
        } finally {
            executor.shutdownNow();
        }

        return results;
    }

    private void submitToolCalls(
            int approved, List<LlmToolCallResponse> calls,
            ExecutorService executor, ToolExecutionBatch batch
    ) {
        for (int i = 0; i < approved; i++) {
            LlmToolCallResponse toolCall = calls.get(i);
            int index = i;

            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            batch.setDeadlinesNanos(i, deadline);

            batch.addFuture(
                    executor.submit(() -> {
                        batch.setToolThread(index, Thread.currentThread());
                        Instant startedAt = Instant.now();
                        batch.setToolStartedAt(index, startedAt);

                        try {
                            return toolExecute(toolCall, index);

                        } finally {
                            batch.setFinishedAtNanos(index, System.nanoTime());
                        }
                    })
            );

        }
    }

    private ToolExecutionResult toolExecute(LlmToolCallResponse toolCall, Integer toolCallIndex) {
        AgentTool tool = toolRegistry.getTool(toolCall.name());
        Object result;
        ToolExecutionStatus status;
        double durationMs = 0.0;


        Instant startedAt = Instant.now();
        if (tool != null) {
            long startNanos = System.nanoTime();
            result = tool.execute(toolCall.arguments());
            durationMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            status = ToolExecutionStatus.SUCCESS;

        } else {
            result = "Tool execution failed: No tool named '%s' is registered."
                    .formatted(toolCall.name());
            status = ToolExecutionStatus.FAILED;
        }

        Thread thread = Thread.currentThread();
        long threadId = thread.threadId();
        boolean isVirtual = thread.isVirtual();

        ToolExecutionTelemetry telemetry = new ToolExecutionTelemetry(
                startedAt,
                durationMs,
                threadId,
                isVirtual
        );

        return new ToolExecutionResult(
                toolCallIndex,
                toolCall.name(),
                toolCall.arguments(),
                result,
                status,
                false,
                telemetry);
    }

    private ToolExecutionResult executeResult(ToolExecutionBatch batch, int index)
            throws TimeoutException, ExecutionException, InterruptedException {

        long remainingNanos =
                batch.getDeadlineNanos(index) - System.nanoTime();

        ToolExecutionResult result = batch.getFuture(index)
                .get(Math.max(0, remainingNanos),
                        TimeUnit.NANOSECONDS);

        if (batch.getFinishedAtNanos(index) - batch.getDeadlineNanos(index) > 0) {
            throw new TimeoutException(
                    "Tool completed after deadline"
            );
        }

        return result;

    }

    private ToolExecutionResult createRejectedResult(
            List<LlmToolCallResponse> calls,
            boolean deadlineExceeded,
            int index
    ) {
        LlmToolCallResponse call = calls.get(index);

        if (call == null || call.name() == null
                || call.name().isBlank()) {

            return createFailedResult(index,deadlineExceeded);
        }

        return createSkippedResult(calls, index,deadlineExceeded);
    }

    private ToolExecutionResult createSkippedResult(List<LlmToolCallResponse> calls, int index, Boolean deadlineExceeded) {
        LlmToolCallResponse call = calls.get(index);

        return new ToolExecutionResult(
                index,
                call.name(),
                call.arguments(),
                "Tool limit reached",
                ToolExecutionStatus.SKIPPED,
                deadlineExceeded,
                new ToolExecutionTelemetry(
                        Instant.now(),
                        0,
                        null,
                        false
                )

        );
    }

    private ToolExecutionResult createFailedResult(int index, Boolean deadlineExceeded) {

        return new ToolExecutionResult(
                index,
                "UNKNOWN",
                null,
                "Tool functions not found",
                ToolExecutionStatus.FAILED,
                deadlineExceeded,
                new ToolExecutionTelemetry(
                        Instant.now(),
                        0,
                        null,
                        false
                )
        );
    }

    private ToolExecutionResult createErrorResult(
            List<LlmToolCallResponse> calls,
            ToolExecutionBatch batch,
            int index,
            ToolExecutionStatus status,
            Boolean deadlineExceeded,
            String errorMessage
    ) {

        if (calls.get(index) == null || calls.get(index).name() == null
                || calls.get(index).name().isBlank()) {

            return createFailedResult(index, deadlineExceeded);
        }
        ToolExecutionTiming timing =
                new ToolExecutionTiming(batch, index);

        Thread thread = batch.getToolThreads(index);

        return new ToolExecutionResult(
                index,
                calls.get(index).name(),
                calls.get(index).arguments(),
                errorMessage,
                status,
                 deadlineExceeded,
                new ToolExecutionTelemetry(
                        timing.getStartedAt(),
                        timing.getDurationMs(),
                        thread == null ? null : thread.threadId(),
                        thread != null && thread.isVirtual()
                )
        );
    }


}
