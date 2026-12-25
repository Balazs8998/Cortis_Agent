package dev.rehm.lingua.llm.ollama.dto.request.tool;


public record OllamaToolRequest(
        String type,
        OllamaToolRequestFunction function
)   {

}
