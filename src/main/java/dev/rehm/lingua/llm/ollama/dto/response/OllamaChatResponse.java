package dev.rehm.lingua.llm.ollama.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.rehm.lingua.conversation.model.interfaces.ClientResponse;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessageDto;

public record OllamaChatResponse(
        String model,
        OllamaMessageDto message,
        boolean done,
        @JsonProperty("done_reason")
        String doneReason,
        @JsonProperty("eval_count")
        Integer evalCount,
        @JsonProperty("prompt_eval_count")
        Long promptEvalCount,
        @JsonProperty("eval_duration")
        Long evalDuration

) implements ClientResponse {

    public static OllamaChatResponse fromClientResponse(
            ClientResponse response
    ) {
        if (response == null) {
            return null;
        }

        return new OllamaChatResponse(
                response.model(),
                OllamaMessageDto.fromClientMessage(response.message()),
                response.done(),
                response.doneReason(),
                response.evalCount(),
                response.promptEvalCount(),
                response.evalDuration()
        );
    }
}
