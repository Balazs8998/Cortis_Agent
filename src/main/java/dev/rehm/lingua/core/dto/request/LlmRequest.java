package dev.rehm.lingua.core.dto.request;

import dev.rehm.lingua.core.dto.LlmConversation;

import java.util.List;

public record LlmRequest(
        String model,
        List<LlmConversation> messages,
        List<LlmToolRequest> tools,
        String format,
        LlmOption options,
        boolean stream,
        Object think,
        Integer keepAlive
) {

}
