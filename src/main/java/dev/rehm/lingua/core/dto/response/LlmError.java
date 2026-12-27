package dev.rehm.lingua.core.dto.response;

public record LlmError(
        String code,
        String message
) {
}
