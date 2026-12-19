package dev.rehm.lingua.llm.ollama.dto.response.tool;

import dev.rehm.lingua.core.contract.ProviderToolCallResponse;

public record OllamaToolCallResponse(
        String type,
        OllamaToolResponseFunction function
) {

    public static  OllamaToolCallResponse clientResponseToLlm(ProviderToolCallResponse response){
        return new OllamaToolCallResponse(
                response.type(),
                new OllamaToolResponseFunction(
                        response.index(),
                         response.name(),
                         response.arguments()
                )
        );
    }
}
