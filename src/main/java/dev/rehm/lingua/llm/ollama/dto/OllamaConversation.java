package dev.rehm.lingua.llm.ollama.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.contract.ProviderConversation;
import dev.rehm.lingua.llm.ollama.dto.response.tool.OllamaToolCallResponse;

import java.util.List;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record OllamaConversation(
            String role,
            @JsonProperty("tool_name")
            String toolName,
            String content,
            @JsonProperty("tool_calls")
            List<OllamaToolCallResponse> toolCalls

    ) implements ProviderConversation {

         public static OllamaConversation clientConversationToLlm(ProviderConversation response){
                 return new OllamaConversation(
                         response.role(),
                         response.toolName(),
                         response.content(),
                         response.toolCalls() == null ? null  : response.toolCalls().stream().map(OllamaToolCallResponse::clientResponseToLlm).toList()
                 );
         }
    }
