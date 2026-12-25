package dev.rehm.lingua.llm.openai.dto.request.tool;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record OpenAiParameters(
        String type,
        Map<String, OpenAiToolProperties> properties,
        List<String> required,
        boolean additionalProperties
) {
}
