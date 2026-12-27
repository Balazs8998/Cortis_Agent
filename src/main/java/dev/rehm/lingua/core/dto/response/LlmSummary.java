package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.item.LlmItem;

public record LlmSummary(
        String type,
        String text
) {
}
