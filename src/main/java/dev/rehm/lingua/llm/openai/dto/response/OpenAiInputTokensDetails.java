package dev.rehm.lingua.llm.openai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenAiInputTokensDetails(
        @JsonProperty("cached_tokens")
        Integer cachedTokens
) {
}
