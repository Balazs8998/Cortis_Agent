package dev.rehm.lingua.core.dto.request;

import dev.rehm.lingua.tool.schema.ToolFunction;

public record LlmToolRequest(
        String type,
        ToolFunction function

        ) {
}
