package dev.rehm.lingua.llm.ollama.dto.request.tool;

import java.util.List;
import java.util.Map;


public record OllamaToolRequestParameters(
        String type,
        Map<String, OllamaToolRequestProperties> properties,
        List<String> required
) {

}
