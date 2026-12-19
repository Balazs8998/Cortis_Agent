package dev.rehm.lingua.core.dto.response;


import dev.rehm.lingua.llm.ollama.dto.OllamaConversation;
import dev.rehm.lingua.llm.ollama.dto.response.OllamaResponse;

public record LlmResponse(
        String model,
        OllamaConversation message,
        boolean done,
        String doneReason,
        Integer evalCount,
        Long promptEvalCount,
        Long evalDuration
) {
    public static LlmResponse clientResponseToLlm(OllamaResponse response) {
         return new LlmResponse(
                 response.model(),
                 response.message(),
                 response.done(),
                 response.doneReason(),
                 response.evalCount(),
                 response.promptEvalCount(),
                 response.evalDuration()
         );
    }
}
