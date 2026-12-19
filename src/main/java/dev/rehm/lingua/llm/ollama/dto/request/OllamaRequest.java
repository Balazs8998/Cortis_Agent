package dev.rehm.lingua.llm.ollama.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.llm.ollama.dto.OllamaConversation;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequest;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public record OllamaRequest(
        String model,
        @NotEmpty
        List<OllamaConversation>messages,
        List<OllamaToolRequest> tools,
        String format,
        OllamaRequestOption options,
        boolean stream,
        Object think,
        @JsonProperty("keep_alive")
        Integer keepAlive
) {

        public static OllamaRequest llmRequestToClient(LlmRequest request){
                 return new OllamaRequest(
                        request.model(),
                        request.messages() == null ? null : request.messages().stream().map(OllamaConversation::clientConversationToLlm).toList(),
                        request.tools() == null ? null : request.tools().stream().map(OllamaToolRequest::LlmToolRequestToClient).toList(),
                        request.format(),
                        request.options() == null ? null :  OllamaRequestOption.llmRequestOptionToClient(request.options()),
                        request.stream(),
                        request.think(),
                        request.keepAlive()
                );
        }
}
