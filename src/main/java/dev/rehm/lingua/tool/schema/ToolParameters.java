package dev.rehm.lingua.tool.schema;

import java.util.List;
import java.util.Map;

public record ToolParameters(
        String type,
        Map<String, ToolProperties> properties,
        List<String> required
) {
}
