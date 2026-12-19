package dev.rehm.lingua.llm.ollama.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.dto.request.LlmOption;

public record OllamaRequestOption(
        @JsonProperty("num_ctx")
        Integer numCtx,
        @JsonProperty("num_predict")
        Integer numPredict,
        Double temperature,
        @JsonProperty("top_p")
        Double topP,
        @JsonProperty("min_p")
        Double minP,
        @JsonProperty("top_k")
        Integer topK,
        @JsonProperty("repeat_penalty")
        Double repeatPenalty
) {
        public static OllamaRequestOption llmRequestOptionToClient(LlmOption option){
                 return new OllamaRequestOption(
                        option.numCtx(),
                        option.numPredict(),
                        option.temperature(),
                        option.topP(),
                        option.minP(),
                        option.topK(),
                        option.repeatPenalty()
                );
        }
}
