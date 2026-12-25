package dev.rehm.lingua.llm.ollama.dto.response.tool;

public record OllamaToolCallResponse(
        String type,
        OllamaToolResponseFunction function

)  {


}
