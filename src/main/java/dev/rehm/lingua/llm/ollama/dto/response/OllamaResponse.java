package dev.rehm.lingua.llm.ollama.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.contract.ProviderResponse;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.llm.ollama.dto.OllamaConversation;

public record OllamaResponse(
        String model,
        OllamaConversation message,
        boolean done,
        @JsonProperty("done_reason")
        String doneReason,
        @JsonProperty("eval_count")
        Integer evalCount,
        @JsonProperty("prompt_eval_count")
        Long promptEvalCount,
        @JsonProperty("eval_duration")
        Long evalDuration


) implements ProviderResponse {
        public static OllamaResponse clientResponseToLlm(ProviderResponse response){
                 return new OllamaResponse(
                         response.model(),
                         OllamaConversation.clientResponseToLlm(response.message()),
                         response.done(),
                         response.doneReason(),
                          response.evalCount(),
                          response.promptEvalCount(),
                          response.evalDuration()
                 );
        }

}