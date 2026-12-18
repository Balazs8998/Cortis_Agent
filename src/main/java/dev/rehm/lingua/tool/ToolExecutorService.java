package dev.rehm.lingua.tool;

import dev.rehm.lingua.agent.context.AgentExecutionContext;
import dev.rehm.lingua.agent.message.MessageFactory;
import dev.rehm.lingua.conversation.model.LlmMessage;
import dev.rehm.lingua.conversation.model.LlmToolCall;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Service
public class ToolExecutorService {

    private final ToolRegistry toolRegistry;
    private static final Logger log =
            LoggerFactory.getLogger(ToolExecutorService.class);

    public ToolExecutorService(ToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
    }


    public List<ToolExecutionResult> toolCallingProcess(
            AgentExecutionContext context
    ) {
        List<LlmToolCall> calls =
                context.getResponse().message().toolCalls();

        int approved = context.getAgentExecutionBudget().reserveBudget(calls.size());
        List<ToolExecutionResult> results = new ArrayList<>();

        ExecutorService executor =
                Executors.newVirtualThreadPerTaskExecutor();

        try {
            ToolExecutionBatch toolExecutionBatch = new ToolExecutionBatch(approved);
            executeMultiTool(executor, toolExecutionBatch, calls, approved);

            for (int i = 0; i < calls.size(); i++) {

                ToolExecutionResult result;

                if (i < approved) {
                    try {

                        result = executeResult(toolExecutionBatch, i);

                    } catch (TimeoutException e) {
                        toolExecutionBatch.getFuture(i).cancel(true);

                        result = createErrorResult(
                                calls, toolExecutionBatch, i,
                                ToolExecutionStatus.TIMEOUT,
                                "Tool execution timed out"
                        );

                    } catch (InterruptedException e) {
                        toolExecutionBatch.getFutures().forEach(f -> f.cancel(true));
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(
                                "Tool execution interrupted", e
                        );

                    } catch (ExecutionException e) {
                        result = createErrorResult(
                                calls, toolExecutionBatch, i,
                                ToolExecutionStatus.FAILED,
                                "Tool execution failed"
                        );
                    }
                } else {
                    result = createRejectedResult(calls, i);
                }
                results.add(result);
                saveToolExecutionMessage(context, result);
            }
        } finally {
            executor.shutdownNow();
        }

        return results;
    }


    public Object choiceTool(String toolName, Map<String, Object> arguments) {

        AgentTool tool = toolRegistry.getTool(toolName);

        if (tool == null) {
            throw new IllegalArgumentException(
                    "Unknown tool: " + toolName
            );
        }

        return tool.execute(arguments);
    }


    private ToolExecutionResult executeTool(LlmToolCall toolCall, int index, Instant executedAt) {
        long start = System.nanoTime();

        String toolName = "UNKNOWN";
        Map<String, Object> arguments = null;

        Thread currentThread = Thread.currentThread();

        try {

            toolName = toolCall.name();

            arguments =
                    toolCall.arguments() == null
                            ? Map.of()
                            : new HashMap<>(toolCall.arguments());


            log.info(
                    "TOOL START: {} | thread={} | virtual={}",
                    toolName,
                    Thread.currentThread().threadId(),
                    Thread.currentThread().isVirtual()
            );

            Object result = choiceTool(toolName, arguments);
            // TODO  Correct the method parameters and argumets!!!!! A1

            return new ToolExecutionResult(
                    toolName,
                    arguments,
                    result,
                    ToolExecutionStatus.SUCCESS,
                    executedAt,
                    (System.nanoTime() - start) / 1_000_000.0,
                    currentThread.threadId(),
                    currentThread.isVirtual(),
                    index

            );

        } catch (Exception e) {

            log.debug(e.getMessage(), e);

            return new ToolExecutionResult(
                    toolName,
                    arguments,
                    e.getMessage(),
                    ToolExecutionStatus.FAILED,
                    executedAt,
                    (System.nanoTime() - start) / 1_000_000.0,
                    currentThread.threadId(),
                    currentThread.isVirtual(),
                    index
            );
        }
    }


    private void executeMultiTool(ExecutorService executor, ToolExecutionBatch toolExecutionBatch,
                                  List<LlmToolCall> calls, int approved) {

        for (int i = 0; i < approved; i++) {
            LlmToolCall call = calls.get(i);
            int index = i;

            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            toolExecutionBatch.setDeadlinesNanos(i, deadline);

            toolExecutionBatch.addFuture(
                    executor.submit(() -> {
                        toolExecutionBatch.setToolThread(index, Thread.currentThread());
                        Instant startedAt = Instant.now();
                        toolExecutionBatch.setToolStartedAt(index, startedAt);


                        try {
                            return executeTool(call, index, startedAt);
                        } finally {
                            toolExecutionBatch.setFinishedAtNanos(index, System.nanoTime());
                        }
                    })
            );
        }
    }

    private ToolExecutionResult executeResult(ToolExecutionBatch toolExecutionBatch,
                                              int index) throws TimeoutException, ExecutionException, InterruptedException {

        long remainingNanos =
                toolExecutionBatch.getDeadlinesNanos(index) - System.nanoTime();


        ToolExecutionResult result = toolExecutionBatch.getFuture(index).get(
                Math.max(0, remainingNanos),
                TimeUnit.NANOSECONDS
        );

        if (toolExecutionBatch.getFinishedAtNanos(index) - toolExecutionBatch.getDeadlinesNanos(index) > 0) {
            throw new TimeoutException(
                    "Tool completed after deadline"
            );
        }

        return result;
    }


    private void saveToolExecutionMessage(AgentExecutionContext context, ToolExecutionResult result) {
        LlmMessage toolMessage = LlmMessage.fromClientMessage(MessageFactory.createToolMessageDto(result.toolName(), result));

        // TODO: Move tool message creation and context update
// to AgentService. ToolExecutorService should only
// return execution results.

        context.addPendingMessage(LlmMessage.fromClientMessage(toolMessage));

    }


    private ToolExecutionResult createSkippedResult(List<LlmToolCall> calls, int index) {
        LlmToolCall call = calls.get(index);

        return new ToolExecutionResult(
                call.name(),
                call.arguments(),
                "Tool limit reached",
                ToolExecutionStatus.SKIPPED,
                Instant.now(),
                0,
                null,
                false,
                index
        );
    }

    private ToolExecutionResult createRejectedResult(
            List<LlmToolCall> calls,
            int index
    ) {
        LlmToolCall call = calls.get(index);

        if (call == null || call.name() == null
                || call.name().isBlank()) {

            return createFailedResult(index);
        }

        return createSkippedResult(calls, index);
    }

    private ToolExecutionResult createFailedResult(int index) {

        return new ToolExecutionResult(
                "UNKNOW",
                null,
                "Tool functions not found",
                ToolExecutionStatus.FAILED,
                Instant.now(),
                0,
                null,
                false,
                index
        );
    }


    private ToolExecutionResult createErrorResult(
            List<LlmToolCall> calls,
            ToolExecutionBatch batch,
            int index,
            ToolExecutionStatus status,
            String errorMessage
    ) {
        ToolExecutionTiming timing =
                new ToolExecutionTiming(batch, index);

        Thread thread = batch.getToolThreads(index);

        return new ToolExecutionResult(
                calls.get(index).name(),
                calls.get(index).arguments(),
                errorMessage,
                status,
                timing.getExecutedAt(),
                timing.getDurationMs(),
                thread == null ? null : thread.threadId(),
                thread != null && thread.isVirtual(),
                index
        );
    }


}
