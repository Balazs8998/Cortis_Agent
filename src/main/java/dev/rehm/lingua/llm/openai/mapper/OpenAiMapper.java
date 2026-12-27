package dev.rehm.lingua.llm.openai.mapper;

import dev.rehm.lingua.common.JsonConverter;
import dev.rehm.lingua.core.dto.item.LlmItem;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.item.LlmReasoning;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.core.dto.response.LlmError;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.dto.response.LlmSummary;
import dev.rehm.lingua.core.dto.response.LlmUsage;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiInput;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiRequest;
import dev.rehm.lingua.llm.openai.dto.response.*;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolCallResponse;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolReasoning;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolSummary;
import dev.rehm.lingua.llm.openai.mapper.CompletionStatus;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
                null,
                false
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

    public LlmSummary fromOpenAiToolSummary(OpenAiToolSummary summary) {
        return new LlmSummary(
                summary.type(),
                summary.text()
        );
    }


    public LlmReasoning fromOpenAiToolReasoning(OpenAiToolReasoning reasoning) {
        return new LlmReasoning(
                reasoning.id(),
                reasoning.type(),
                reasoning.summary() == null ? null : reasoning.summary().stream().map(this::fromOpenAiToolSummary).toList()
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

        List<LlmItem> items = new ArrayList<>();
        List<LlmToolCallResponse> toolCalls = new ArrayList<>();
        boolean hasMessage = false;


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

            } else if (output instanceof OpenAiToolReasoning reasoning) {
                items.add(fromOpenAiToolReasoning(reasoning));
            }
        }

        for (OpenAiOutput openAiOutput : response.output()) {
            if (openAiOutput instanceof OpenAiMessage message) {
                hasMessage = true;

                StringBuilder messageBuilder = new StringBuilder();

                for (OpenAiContent content : message.content()) {
                    messageBuilder.append(content.text()).append("\n");
                }
                items.add(new LlmMessage(
                        message.id(),
                        message.type(),
                        message.role(),
                        null,
                        messageBuilder.toString(),
                        new ArrayList<>(toolCalls)
                ));

                toolCalls.clear();

            }
            if (!hasMessage && !toolCalls.isEmpty()) {
                items.add(new LlmMessage(
                        null,
                        "message",
                        "assistant",
                        null,
                        null,
                        toolCalls
                ));
            }
        }

        CompletionStatus completionStatus = resolveCompletionStatus(response);

        return new LlmResponse(
                response.id(),
                response.model(),
                items,
                completionStatus.done(),
                completionStatus.doneReason(),
                fromOpenAiUsage(response.usage()),
                null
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
