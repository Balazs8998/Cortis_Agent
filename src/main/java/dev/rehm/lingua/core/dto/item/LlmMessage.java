package dev.rehm.lingua.core.dto.item;

import java.util.List;

public record LlmMessage(
        String id,
        String type,
        String role,
        String toolName,
        String content,
        List<LlmToolCallResponse> toolCalls
)
        implements  LlmItem {
}
