package dev.rehm.lingua.llm.openai.mapper;

import dev.rehm.lingua.common.JsonConverter;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.item.LlmReasoning;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.core.dto.request.LlmToolRequest;
import dev.rehm.lingua.core.dto.response.LlmError;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.dto.response.LlmSummary;
import dev.rehm.lingua.core.dto.response.LlmUsage;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiInput;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiRequest;
import dev.rehm.lingua.llm.openai.dto.request.tool.OpenAiTool;
import dev.rehm.lingua.llm.openai.dto.request.tool.OpenAiToolParameters;
import dev.rehm.lingua.llm.openai.dto.request.tool.OpenAiToolProperties;
import dev.rehm.lingua.llm.openai.dto.response.*;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolCallResponse;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiReasoning;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiSummary;
import dev.rehm.lingua.tool.schema.LlmToolFunction;
import dev.rehm.lingua.tool.schema.LlmToolParameters;
import dev.rehm.lingua.tool.schema.LlmToolProperties;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class OpenAiMapper {

    private final JsonConverter jsonConverter;

    public OpenAiMapper(JsonConverter jsonConverter) {
        this.jsonConverter = jsonConverter;
    }

    public OpenAiRequest mapToOpenAiRequest(LlmRequest llmRequest) {
        if (llmRequest == null)
            throw new IllegalArgumentException("LlmRequest cannot be null");
        if (llmRequest.messages() == null)
            throw new IllegalArgumentException("Messages cannot be null");
        if (llmRequest.model() == null || llmRequest.model().isBlank())
            throw new IllegalArgumentException("Model cannot be null");
        return new OpenAiRequest(
                llmRequest.model(),
                llmRequest.messages().stream().map(this::mapToOpenAiInput).toList(),
                llmRequest.tools() == null ? null : llmRequest.tools().stream().map(this::mapToOpenAiTool).toList(),
                false
        );
    }

    public OpenAiTool  mapToOpenAiTool(LlmToolRequest tool) {
        if (tool == null)
            throw new IllegalArgumentException("LlmTool cannot be null");
        return new OpenAiTool(
                "function",
                tool.function().name(),
                tool.function().description(),
                mapToOpenAiToolParameters(tool.function().parameters()),
                false
        );
    }

    public OpenAiToolParameters  mapToOpenAiToolParameters(LlmToolParameters parameters) {
        if (parameters == null)
            throw new IllegalArgumentException("LlmParameters cannot be null");
        return new OpenAiToolParameters(
           parameters.type(),
                parameters.properties().entrySet().stream()
                        .collect(Collectors.toMap(
                                 Map.Entry::getKey,
                                 entry -> mapToOpenAiToolProperties(entry.getValue())
                        )),
                parameters.required(),
                false
        );
    }

    public OpenAiToolProperties  mapToOpenAiToolProperties(LlmToolProperties properties) {
        if (properties == null)
            throw new IllegalArgumentException("LlmProperties cannot be null");
        return new OpenAiToolProperties(
                properties.type(),
                properties.description()
        );
    }

    public OpenAiInput mapToOpenAiInput(LlmMessage llmMessage) {
        if (llmMessage == null)
            throw new IllegalArgumentException("LlmMessage cannot be null");
        if (llmMessage.role() == null)
            throw new IllegalArgumentException("Role cannot be null");

        return new OpenAiInput(
                switch (llmMessage.role().toLowerCase(Locale.ROOT)) {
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

    public LlmToolCallResponse fromOpenAiToolCallResponse(OpenAiToolCallResponse toolcall) {
        return new LlmToolCallResponse(
                toolcall.id(),
                toolcall.type(),
                toolcall.status(),
                toolcall.callId(),
                null,
                toolcall.name(),
                jsonConverter.deserialize(toolcall.arguments(), new TypeReference<Map<String, Object>>() {
                })
        );
    }

    public OpenAiToolCallResponse toOpenAiToolCallResponse(LlmToolCallResponse toolCall) {

        return new OpenAiToolCallResponse(
                toolCall.id(),
                toolCall.type(),
                toolCall.status(),
                toolCall.callId(),
                toolCall.name(),
                jsonConverter.serialize(toolCall.arguments())
        );
    }

    public LlmSummary fromOpenAiSummary(OpenAiSummary summary) {
        return new LlmSummary(
                summary.type(),
                summary.text()
        );
    }


    public LlmReasoning fromOpenAiReasoning(OpenAiReasoning reasoning) {
        return new LlmReasoning(
                reasoning.id(),
                reasoning.type(),
                reasoning.summary() == null ? null : reasoning.summary().stream().map(this::fromOpenAiSummary).toList()
        );
    }

    public CompletionStatus resolveCompletionStatus(OpenAiResponse response) {

        return switch (response.status()) {
            case "completed" -> new CompletionStatus(
                    true,
                    "success",
                    null
            );

            case "failed" -> {
                if (response.error().code() != null || !response.error().message().isBlank()) {
                    LlmError error = new LlmError(
                            response.error().code(),
                            response.error().message()
                    );
                    CompletionStatus result = new CompletionStatus(
                            false,
                            "failed",
                            error
                    );

                    yield result;
                } else {
                    CompletionStatus alternativeResult = new CompletionStatus(
                            false,
                            "unknown",
                            null
                    );
                    yield alternativeResult;
                }
            }
            case "incomplete" -> {
                if (!response.incompleteDetails().reason().isBlank()) {
                    CompletionStatus result = new CompletionStatus(
                            false,
                            "length",
                            null
                    );
                    yield result;
                } else {
                    CompletionStatus alternativeResult = new CompletionStatus(
                            false,
                            "unknown",
                            null
                    );
                    yield alternativeResult;
                }
            }

            default -> {
                CompletionStatus result = new CompletionStatus(
                        false,
                        "unknown",
                        null
                );
                yield result;
            }
        };
    }


    public LlmResponse fromOpenAiResponse(OpenAiResponse response) {

        List<LlmMessage> llmMessages = new ArrayList<>();
        List<LlmToolCallResponse> toolCalls = new ArrayList<>();
        List<LlmReasoning> reasonings = new ArrayList<>();
        boolean hasMessage = false;
        StringBuilder messageBuilder = new StringBuilder();
        LlmMessage llmMessage = null;

        for (OpenAiOutput output : response.output()) {

            if (output instanceof OpenAiToolCallResponse toolCall) {
                toolCalls.add(new LlmToolCallResponse(
                        toolCall.id(),
                        toolCall.type(),
                        toolCall.status(),
                        toolCall.callId(),
                        null,
                        toolCall.name(),
                        jsonConverter.deserialize(toolCall.arguments(), new TypeReference<Map<String, Object>>() {
                        })
                ));

            } else if (output instanceof OpenAiReasoning reasoning) {
                reasonings.add(fromOpenAiReasoning(reasoning));
            }
        }

        for (OpenAiOutput openAiOutput : response.output()) {
            if (openAiOutput instanceof OpenAiMessage message) {
                hasMessage = true;
                for (OpenAiContent content : message.content()) {
                    messageBuilder.append(content.text()).append("\n");
                }

            }
            if (!hasMessage && !toolCalls.isEmpty()) {
                llmMessage = new LlmMessage(
                        "assistant",
                        null,
                        null,
                        toolCalls
                );

            }
        }
        llmMessage = new LlmMessage(
                "assistant",
                null,
                messageBuilder.toString(),
                toolCalls
        );


        CompletionStatus completionStatus = resolveCompletionStatus(response);

        return new LlmResponse(
                response.id(),
                response.model(),
                completionStatus.done(),
                completionStatus.doneReason(),
                llmMessage,
              response.error() == null ? null : fromOpenAiError(response.error()),
                reasonings,
                 fromOpenAiUsage(response.usage()),
                null
        );


    }

    public LlmError fromOpenAiError(OpenAiError openAiError) {
        return new LlmError(
                openAiError.code(),
                openAiError.message()
        );
    }



    public LlmUsage fromOpenAiUsage(OpenAiUsage openAiUsage) {
        return new LlmUsage(
                openAiUsage.inputTokens(),
                openAiUsage.outputTokens(),
                openAiUsage.inputTokensDetails().cachedTokens(),
                openAiUsage.outputTokensDetails().reasoningTokens(),
                openAiUsage.totalTokens()

        );
    }

}
