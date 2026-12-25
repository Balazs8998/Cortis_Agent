package dev.rehm.lingua.llm.openai.dto.response;

import java.util.List;

public record OpenAiContent(
        String type,
        String text,
        List<Object> annotations

) {
}
