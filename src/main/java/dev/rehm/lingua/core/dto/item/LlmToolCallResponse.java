package dev.rehm.lingua.core.dto.item;

import java.util.Map;

public record LlmToolCallResponse(
        String id,
        String type,
        String status,
        String callId,
        Integer index,
        String name,
        Map<String, Object> arguments

) implements LlmItem {

}
