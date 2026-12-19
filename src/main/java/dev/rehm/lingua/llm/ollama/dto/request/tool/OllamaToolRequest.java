package dev.rehm.lingua.llm.ollama.dto.request.tool;

import dev.rehm.lingua.core.dto.request.LlmToolRequest;

public record OllamaToolRequest(
        String type,
        OllamaToolRequestFunction function
)   {
    public static  OllamaToolRequest LlmToolRequestToClient(LlmToolRequest tool) {
        return new OllamaToolRequest(
                tool.type(),
                OllamaToolRequestFunction.LlmToolFunctionToClient(tool.function())
        );
    }
}
