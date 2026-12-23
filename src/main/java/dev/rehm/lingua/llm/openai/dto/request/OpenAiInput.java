package dev.rehm.lingua.llm.openai.dto.request;

public record OpenAiInput(
        String role,
        String content
) {
}
