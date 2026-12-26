package dev.rehm.lingua.core.dto.item;

import java.util.List;

public record LlmReasoning(
        String id,
        String type,
        List<LlmSummary> summary

) implements LlmItem {
}
