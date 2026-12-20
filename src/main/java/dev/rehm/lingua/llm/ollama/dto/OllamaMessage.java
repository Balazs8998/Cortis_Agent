package dev.rehm.lingua.llm.ollama.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.contract.ProviderMessage;
import dev.rehm.lingua.llm.Role;
import dev.rehm.lingua.llm.ollama.dto.response.tool.OllamaToolCallResponse;

import java.util.List;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record OllamaMessage(
            Role role,
            @JsonProperty("tool_name")
            String toolName,
            String content,
            @JsonProperty("tool_calls")
            List<OllamaToolCallResponse> toolCalls

    ) implements ProviderMessage {

         public static OllamaMessage fromLlmConversation(ProviderMessage response){
                 return new OllamaMessage(
                         response.role(),
                         response.toolName(),
                         response.content(),
                         response.toolCalls() == null ? null :  response.toolCalls().stream().map(OllamaToolCallResponse::fromLlmToolCall).toList()
                 );
         }
    }
