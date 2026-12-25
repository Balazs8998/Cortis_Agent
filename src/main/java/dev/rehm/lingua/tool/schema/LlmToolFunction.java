package dev.rehm.lingua.tool.schema;

public record LlmToolFunction(
        String name,
        String description,
        LlmToolParameters parameters
) {
}