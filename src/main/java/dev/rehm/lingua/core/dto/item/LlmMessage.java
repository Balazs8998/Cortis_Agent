package dev.rehm.lingua.core.dto.item;

public record LlmMessage(
        String role,
        String toolName,
        String content)
        implements  LlmItem {
}
