package dev.rehm.lingua.llm.ollama.dto.request.tool;

import dev.rehm.lingua.tool.schema.LlmToolParameters;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record OllamaToolRequestParameters(
        String type,
        Map<String, OllamaToolRequestProperties> properties,
        List<String> required
) {
     public static OllamaToolRequestParameters fromLlmToolParameters(LlmToolParameters parameters) {
        return new OllamaToolRequestParameters(
                parameters.type(),
                parameters.properties() == null ? null : parameters.properties()
                        .entrySet()
                        .stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> OllamaToolRequestProperties
                                        .fromLlmToolProperties(entry.getValue())
                        )),
                parameters.required()
        );
    }
}
