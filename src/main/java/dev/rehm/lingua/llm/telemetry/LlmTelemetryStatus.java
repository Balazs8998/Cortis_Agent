package dev.rehm.lingua.llm.telemetry;

public enum LlmTelemetryStatus {
    SUCCESS,
    EMPTY_RESPONSE,
    TRUNCATED,
    FAILED,
    TIMEOUT,
    INCOMPLETE
}
