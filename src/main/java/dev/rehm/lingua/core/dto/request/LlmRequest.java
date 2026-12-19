package dev.rehm.lingua.core.dto.request;

import dev.rehm.lingua.llm.ollama.dto.OllamaConversation;
import dev.rehm.lingua.llm.ollama.dto.request.OllamaRequestOption;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequest;

import java.util.List;

public record LlmRequest(
        String model,
        List<OllamaConversation> messages,
        List<OllamaToolRequest> tools,
        String format,
        OllamaRequestOption options,
        boolean stream,
        Object think,
        Integer keepAlive
) {

}
