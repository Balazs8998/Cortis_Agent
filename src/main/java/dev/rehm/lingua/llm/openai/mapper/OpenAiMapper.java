package dev.rehm.lingua.llm.openai.mapper;

import dev.rehm.lingua.common.JsonConverter;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiInput;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiRequest;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolCallResponse;
import tools.jackson.core.type.TypeReference;


import java.util.Locale;
import java.util.Map;


public class OpenAiMapper {

    private final JsonConverter jsonConverter;

    public OpenAiMapper(JsonConverter jsonConverter) {
        this.jsonConverter = jsonConverter;
    }

    public static OpenAiRequest mapToOpenAiRequest(LlmRequest llmRequest) {
         if (llmRequest == null)
             throw new IllegalArgumentException("LlmRequest cannot be null");
         if (llmRequest.messages() == null)
             throw  new IllegalArgumentException("Messages cannot be null");
         if (llmRequest.model() == null || llmRequest.model().isBlank())
              throw new IllegalArgumentException("Model cannot be null");
        return new OpenAiRequest(
                llmRequest.model(),
                llmRequest.messages().stream().map(OpenAiMapper::mapToOpenAiInput).toList(),
                null,
                false
        );
    }
    
    public static OpenAiInput  mapToOpenAiInput(LlmMessage llmMessage) {
        if (llmMessage == null)
             throw new IllegalArgumentException("LlmMessage cannot be null");
        if (llmMessage.role() == null)
             throw new IllegalArgumentException("Role cannot be null");

        return new OpenAiInput(
                switch (llmMessage.role().toLowerCase(Locale.ROOT)){
                     case "user":
                         yield "user";
                     case "assistant":
                         yield "assistant";
                     case "system":
                         yield "developer";
                    default:
                        throw new IllegalArgumentException("Unexpected value: " + llmMessage.role().toLowerCase(Locale.ROOT));
                },
                 llmMessage.content()
        );
    }

    public LlmToolCallResponse fromOpenAiToolCallResponse(OpenAiToolCallResponse toolcall){
        return new LlmToolCallResponse(
                 toolcall.id(),
                 toolcall.type(),
                toolcall.status(),
                toolcall.callId(),
                null,
                toolcall.name(),
                jsonConverter.deserialize(toolcall.arguments(), new TypeReference<Map<String, Object>>(){})
        );
    }

    public OpenAiToolCallResponse toOpenAiToolCallResponse(LlmToolCallResponse toolCall){

        return new OpenAiToolCallResponse(
                toolCall.id(),
                toolCall.type(),
                toolCall.status(),
                toolCall.callId(),
                toolCall.name(),
                jsonConverter.serialize( toolCall.arguments())
        );
    }


}
