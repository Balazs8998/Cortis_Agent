package dev.rehm.lingua.core.dto.request;

import dev.rehm.lingua.tool.schema.LlmToolFunction;

public record LlmToolRequest(
        String type,
        LlmToolFunction function

        ) {
}
