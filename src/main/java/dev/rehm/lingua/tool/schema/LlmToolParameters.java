package dev.rehm.lingua.tool.schema;

import java.util.List;
import java.util.Map;

public record LlmToolParameters(
        String type,
        Map<String, LlmToolProperties> properties,
        List<String> required
) {
}
