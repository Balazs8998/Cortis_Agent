package dev.rehm.lingua.llm.ollama.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessage;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequest;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public record OllamaRequest(
        String model,
        @NotEmpty
        List<OllamaMessage>messages,
        List<OllamaToolRequest> tools,
        String format,
        OllamaRequestOption options,
        boolean stream,
        Object think,
        @JsonProperty("keep_alive")
        Integer keepAlive
) {

}
