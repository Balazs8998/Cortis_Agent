package dev.rehm.lingua.llm.openai.dto.response.tool;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.llm.openai.dto.request.tool.OpenAiToolProperties;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiOutput;

import java.util.Map;

public record OpenAiToolFunctionCall(
        String id,
        String type,
        String status,
        @JsonProperty("call_id")
        String callId,
        String name,
        Map<String, OpenAiToolProperties> arguments
) implements OpenAiOutput {
}
