package dev.rehm.lingua.llm.ollama.dto.request.tool;

import dev.rehm.lingua.tool.schema.LlmToolFunction;

public record OllamaToolRequestFunction(
        String name,
        String description,
        OllamaToolRequestParameters parameters
) {
    public static  OllamaToolRequestFunction LlmToolFunctionToClient(LlmToolFunction tool) {
        return new OllamaToolRequestFunction(
                tool.name(),
                tool.description(),
                tool.parameters() == null ? null : OllamaToolRequestParameters.LlmToolRequestParametersToClient(tool.parameters())
        );
    }
}
