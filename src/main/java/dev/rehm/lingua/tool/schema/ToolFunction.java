package dev.rehm.lingua.tool.schema;

public record ToolFunction(
        String name,
        String description,
        ToolParameters parameters
) {
}