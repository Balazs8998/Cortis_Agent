package dev.rehm.lingua.core.dto.item;

public record LlmSummary(
        String type,
        String text
) implements LlmItem {
}
