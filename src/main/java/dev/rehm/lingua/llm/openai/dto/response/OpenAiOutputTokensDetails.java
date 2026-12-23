package dev.rehm.lingua.llm.openai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenAiOutputTokensDetails(
         @JsonProperty("reasoning_tokens")
         Integer reasoningTokens
) {
}
