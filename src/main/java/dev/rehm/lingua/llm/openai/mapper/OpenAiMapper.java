package dev.rehm.lingua.llm.openai.mapper;

import dev.rehm.lingua.core.dto.LlmMessage;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.dto.response.LlmUsage;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiInput;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiRequest;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiContent;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiOutput;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiResponse;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiUsage;

import java.util.List;
import java.util.Locale;


public class OpenAiMapper {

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

    public static LlmResponse fromOpenAiResponse(OpenAiResponse openAiResponse){

        OpenAiOutput output =  openAiResponse.output().stream()
                .filter(openAiOutput -> "message".equalsIgnoreCase(openAiOutput.type()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("message output not found"));
        OpenAiContent messageContent = output.content().stream()
                .filter(content -> "output_text".equalsIgnoreCase(content.type()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("content output not found"));

        LlmResponse response = new LlmResponse(
                openAiResponse.id(),
                openAiResponse.model(),
                new LlmMessage(
                        output.role(),
                        null,
                        messageContent.text(),
                        List.of()
                ),
                switch (openAiResponse.status().toLowerCase(Locale.ROOT)){
                    case "completed":
                        yield true;
                    default:
                        yield  false;
                },
                switch (openAiResponse.status().toLowerCase(Locale.ROOT)){
                    case "completed":
                        yield "stop";
                    case "incomplete":
                        yield "stop";
                    default:
                        yield  "UNKNOWN";
                },
                fromOpenaiUsage(openAiResponse.usage()),
                null
        );

        return response;
    }

    public static LlmUsage fromOpenaiUsage(OpenAiUsage usage){
         return new LlmUsage(
                 usage.inputTokens(),
                 usage.outputTokens(),
                 usage.inputTokensDetails().cachedTokens(),
                 usage.outputTokensDetails().reasoningTokens(),
                 usage.totalTokens()
         );
    }

    public static LlmMessage fromOpenAiOutput(OpenAiOutput openAiOutput){
        if (openAiOutput == null){
             throw new IllegalArgumentException("OpenAiOutput cannot be null");
        }
        if (openAiOutput.role() == null || openAiOutput.role().isBlank()){
            throw  new IllegalArgumentException("Role cannot be null");
        }
         OpenAiContent messageContent = openAiOutput.content().stream()
                .filter(content -> "output_text".equalsIgnoreCase(content.type()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("content output not found"));

        return new LlmMessage(
                switch (openAiOutput.role().toLowerCase(Locale.ROOT)){
                    case "user":
                        yield "user";
                    case "assistant":
                        yield "assistant";
                    case "developer":
                        yield "system";
                    default:
                        throw new IllegalArgumentException("Unexpected value: " + openAiOutput.role().toLowerCase(Locale.ROOT));
                },
                null,
                messageContent.text(),
                List.of()
        );

    }
}
