package dev.rehm.lingua.llm.ollama.dto.request.tool;

import dev.rehm.lingua.core.dto.request.LlmToolRequest;

public record OllamaToolRequest(
        String type,
        OllamaToolRequestFunction function
)   {
    public static  OllamaToolRequest fromLlmToolRequest(LlmToolRequest tool) {
        return new OllamaToolRequest(
                tool.type(),
                OllamaToolRequestFunction.fromLlmToolFunction(tool.function())
        );
    }
}
