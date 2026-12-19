package dev.rehm.lingua.llm.ollama.dto.request.tool;

import dev.rehm.lingua.tool.schema.LlmToolProperties;

public record OllamaToolRequestProperties(
        String type,
        String description
) {
     public static OllamaToolRequestProperties llmToolRequestPropertiesToClient(LlmToolProperties properties) {
        return new OllamaToolRequestProperties(
                properties.type(),
                properties.description()
        );
    }
}
