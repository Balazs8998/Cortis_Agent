package dev.rehm.lingua.llm.ollama.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessage;

public record OllamaResponse(
        String model,
        OllamaMessage message,
        boolean done,
        @JsonProperty("done_reason")
        String doneReason,
        @JsonProperty("eval_count")
        Long evalCount,
        @JsonProperty("prompt_eval_count")
        Long promptEvalCount,
        @JsonProperty("eval_duration")
        Long evalDuration,
        @JsonProperty("load_duration")
        Long loadDuration,
        @JsonProperty("prompt_eval_duration")
        Long promptEvalDuration,
        @JsonProperty("total_duration")
        Long totalDuration


)  {


}