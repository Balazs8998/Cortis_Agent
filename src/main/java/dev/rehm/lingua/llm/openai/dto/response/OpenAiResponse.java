package dev.rehm.lingua.llm.openai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.core.provider.config.ProviderResponse;

import java.util.List;

public record OpenAiResponse(
        String id,
        String object,
        @JsonProperty("created_at")
        Long createdAt,
        String model,
        String status,
        OpenAiError error,
        @JsonProperty("incomplete_details")
        OpenAiIncompleteDetails incompleteDetails,
        List<OpenAiOutput> output,
        OpenAiUsage usage
)  implements ProviderResponse {
}
