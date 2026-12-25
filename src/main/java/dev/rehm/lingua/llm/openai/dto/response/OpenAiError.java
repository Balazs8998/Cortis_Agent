package dev.rehm.lingua.llm.openai.dto.response;

public record OpenAiError(
        String code,
        String message
) {
}
