package dev.rehm.lingua.core.execution;


public enum AgentTerminationReason {
    COMPLETED,
    ITERATION_LIMIT_REACHED,
    TOOL_LIMIT_REACHED,
    FAILED
}