package dev.rehm.lingua.llm.openai.dto.response;

import java.util.List;

public record OpenAiMessage (
        String id,
        String type,
        String status,
        String role,
        List<OpenAiContent> content
) implements OpenAiOutput {
}
