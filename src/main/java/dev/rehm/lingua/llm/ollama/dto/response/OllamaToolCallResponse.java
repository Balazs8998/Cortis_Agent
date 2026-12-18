package dev.rehm.lingua.llm.ollama.dto.response;

import dev.rehm.lingua.conversation.model.interfaces.ClientToolCall;

import java.util.Map;

public record OllamaToolCallResponse(
        String type,
        OllamaToolResponseFunction function
) implements ClientToolCall {

    @Override
    public Integer index() {
        if (function == null) {
            return null;
        }
        return this.function.index();
    }

    @Override
    public String name() {
        if (function == null) {
            return null;
        }
        return this.function.name();
    }

    @Override
    public Map<String, Object> arguments() {
         if (function == null) {
            return null;
        }
        return this.function.arguments();

    }

    public static OllamaToolCallResponse fromClientToolCall(
            ClientToolCall toolCall
    ) {
        if (toolCall == null) {
            return null;
        }

        return new OllamaToolCallResponse(
                toolCall.type(),
                new OllamaToolResponseFunction(
                        toolCall.index(),
                        toolCall.name(),
                        toolCall.arguments()
                )
        );
    }

}
