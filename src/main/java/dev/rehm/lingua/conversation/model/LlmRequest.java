package dev.rehm.lingua.conversation.model;

import dev.rehm.lingua.llm.ollama.dto.request.RequestTool;

import java.util.List;

public record LlmRequest(
        String model,
        List<LlmMessage> messages,
        List<RequestTool> tools,
        String format,
        LlmOption options,
        boolean stream,
        Object think,
        Integer keepAlive
) {
}
