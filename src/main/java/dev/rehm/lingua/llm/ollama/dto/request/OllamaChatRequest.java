package dev.rehm.lingua.llm.ollama.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.conversation.model.LlmRequest;
import dev.rehm.lingua.conversation.model.interfaces.ClientRequest;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessageDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public record OllamaChatRequest(
        String model,
        @NotEmpty
        List<OllamaMessageDto> messages,
        List<RequestTool> tools,
        String format,
        OllamaRequestOption options,
        boolean stream,
        Object think,
        @JsonProperty("keep_alive")
        Integer keepAlive
) implements ClientRequest {

        public static OllamaChatRequest fromLlmRequest(LlmRequest request) {

                  return new OllamaChatRequest(
                          request.model(),
                          request.messages().stream().map(OllamaMessageDto::fromClientMessage).toList(),
                          request.tools(),
                          request.format(),
                          OllamaRequestOption.fromLlmOption(request.options()),
                          request.stream(),
                          request.think(),
                          request.keepAlive()
                  );
        }
}
