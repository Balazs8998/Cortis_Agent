package dev.rehm.lingua.llm.openai.dto.response.tool;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiOutput;

public record OpenAiToolCallResponse(
        String id,
        String type,
        String status,
        @JsonProperty("call_id")
        String callId,
        String name,
        String arguments
) implements OpenAiOutput {
}
