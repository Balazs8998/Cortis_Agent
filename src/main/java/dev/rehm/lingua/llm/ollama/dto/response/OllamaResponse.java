package dev.rehm.lingua.llm.ollama.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.provider.config.ProviderResponse;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessage;

public record OllamaResponse(
        String model,
        OllamaMessage message,
        boolean done,
        @JsonProperty("done_reason")
        String doneReason,
        @JsonProperty("prompt_eval_count")
        Integer promptEvalCount,
        @JsonProperty("eval_count")
        Integer evalCount,
        @JsonProperty("prompt_eval_duration")
        Long promptEvalDuration,
        @JsonProperty("eval_duration")
        Long evalDuration,
        @JsonProperty("load_duration")
        Long loadDuration,
        @JsonProperty("total_duration")
        Long totalDuration
)  implements ProviderResponse {
}