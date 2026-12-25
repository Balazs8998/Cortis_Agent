package dev.rehm.lingua.core.execution;

import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.llm.telemetry.LlmTelemetry;
import dev.rehm.lingua.tool.execution.ToolExecutionResult;

import java.util.List;
import java.util.Set;

public record AgentExecutionResult(

        LlmResponse response,
        int remainingToolCalls,
        int remainingIterations,
        List<ToolExecutionResult> toolExecutionResults,
        int toolCalls,
        int successful,
        int failed,
        AgentTerminationReason agentTerminationReason,
        Set<AgentResponseIssue> agentResponseIssues,
        LlmTelemetry llmTelemetry


) {
}