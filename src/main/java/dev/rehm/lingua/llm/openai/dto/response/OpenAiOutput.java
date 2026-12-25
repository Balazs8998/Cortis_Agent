package dev.rehm.lingua.llm.openai.dto.response;

import java.util.List;

public record OpenAiOutput(
        String id,
        String type,
        String role,
        String status,
        List<OpenAiContent> content

) {
}
