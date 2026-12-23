package dev.rehm.lingua.llm.openai.dto.response;

public record OpenAiOutput(
        String id,
        String type,
        String role,
        String status,
        OpenAiContent content

) {
}
