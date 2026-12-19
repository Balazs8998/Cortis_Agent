package dev.rehm.lingua.llm.ollama.dto.response.tool;

import dev.rehm.lingua.common.exception.classes.UnexpectedNullValueException;
import dev.rehm.lingua.core.contract.ProviderToolCallResponse;

import java.util.Map;

public record OllamaToolCallResponse(
        String type,
        OllamaToolResponseFunction function

) implements ProviderToolCallResponse {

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

    @Override
    public Integer index() {

        if (this.function() == null){
            throw new UnexpectedNullValueException(
                    "index",
                    "function",
                    null,
                    "The tool call function must not be null.",
                    "TOOL_CALL_FUNCTION_NULL"
            );
        }

        return this.function.index();
    }

    @Override
    public String name() {

        if (this.function() == null){
            throw new UnexpectedNullValueException(
                    "name",
                    "function",
                    null,
                    "The tool call function must not be null.",
                    "TOOL_CALL_FUNCTION_NULL"
            );
        }

        return this.function.name();
    }

    @Override
    public Map<String, Object> arguments() {

        if (this.function() == null){
            throw new UnexpectedNullValueException(
                    "arguments",
                    "function",
                    null,
                    "The tool call function must not be null.",
                    "TOOL_CALL_FUNCTION_NULL"
            );
        }

        return this.function.arguments();
    }
}
