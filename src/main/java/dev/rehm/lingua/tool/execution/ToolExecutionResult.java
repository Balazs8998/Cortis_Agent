package dev.rehm.lingua.tool.execution;

import java.time.Instant;
import java.util.Map;

public record ToolExecutionResult(

        Integer toolCallIndex,
        String toolName,
        Map<String,Object> arguments,
        Object result,
        ToolExecutionStatus status,
        Boolean deadlineExceeded,
        ToolExecutionTelemetry telemetry



) {


}