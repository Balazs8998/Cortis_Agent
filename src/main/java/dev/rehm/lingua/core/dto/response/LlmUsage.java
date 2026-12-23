package dev.rehm.lingua.core.dto.response;

public record LlmUsage(
        Integer inputTokens,
        Integer outputTokens,
        Integer cachedTokens,
        Integer reasoningTokens,
        Integer totalTokens
) {
}
