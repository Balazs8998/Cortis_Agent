package dev.rehm.lingua.llm.ollama.dto.request.tool;

public record OllamaToolRequestFunction(
        String name,
        String description,
        OllamaToolRequestParameters parameters
) {

}
