package dev.rehm.lingua.llm.openai.dto.request.tool;

import java.util.List;
import java.util.Map;

public record OpenAiToolParameters(
        String type,
        Map<String, OpenAiToolProperties> properties,
        List<String> required,
        boolean additionalProperties
) {
}
