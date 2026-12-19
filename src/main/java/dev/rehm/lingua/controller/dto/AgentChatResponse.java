package dev.rehm.lingua.controller.dto;


import dev.rehm.lingua.core.execution.AgentResponseIssue;
import dev.rehm.lingua.core.execution.AgentTerminationReason;
import dev.rehm.lingua.tool.execution.ToolExecutionResult;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public record AgentChatResponse(
        UUID conversationId,
        String message,
        int remainingToolCalls,
        int remainingIterations,
        List<ToolExecutionResult> toolExecutionResults,
        int toolCalls,
        int successful,
        int failed,
        AgentTerminationReason agentTerminationReason,
        Set<AgentResponseIssue> agentResponseIssues,
        String doneReason,
        Integer evalCount,
        Long promptEvalCount,
        Long evalDuration
) {
}
