package dev.rehm.lingua.conversation.model;

import dev.rehm.lingua.conversation.model.interfaces.ClientMessage;
import dev.rehm.lingua.conversation.model.interfaces.ClientResponse;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessageDto;
import dev.rehm.lingua.llm.ollama.dto.response.OllamaChatResponse;

public record LlmResponse(
        String model,
        LlmMessage message,
        boolean done,
        String doneReason,
        Integer evalCount,
        Long promptEvalCount,
        Long evalDuration

) implements ClientResponse {

    public static LlmResponse fromClientResponse(ClientResponse response){
         return new LlmResponse(
                response.model(),
                LlmMessage.fromClientMessage(response.message()),
                response.done(),
                response.doneReason(),
                response.evalCount(),
                response.promptEvalCount(),
                response.evalDuration()
        );
    }

}
