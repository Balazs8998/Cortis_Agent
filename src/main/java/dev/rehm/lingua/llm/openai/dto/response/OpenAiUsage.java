package dev.rehm.lingua.llm.openai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenAiUsage(
        @JsonProperty("input_tokens")
        Integer inputTokens,
        @JsonProperty("input_tokens_details")
        OpenAiInputTokensDetails inputTokensDetails,
        @JsonProperty("output_tokens")
        Integer outputTokens,
        @JsonProperty("output_tokens_details")
        OpenAiOutputTokensDetails outputTokensDetails,
        @JsonProperty("total_tokens")
        Integer totalTokens

) {
}
