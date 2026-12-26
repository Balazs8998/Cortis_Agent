package dev.rehm.lingua.core.dto.request;

import dev.rehm.lingua.core.dto.item.LlmMessage;

import java.util.List;

public record LlmRequest(
        String model,
        List<LlmMessage> messages,
        List<LlmToolRequest> tools,
        String format,
        LlmOption options,
        boolean stream,
        Object think,
        Integer keepAlive
) {

}
