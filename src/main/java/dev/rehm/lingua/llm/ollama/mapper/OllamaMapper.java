package dev.rehm.lingua.llm.ollama.mapper;

import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.request.LlmOption;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.request.LlmToolRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.dto.response.LlmTiming;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.core.dto.response.LlmUsage;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessage;
import dev.rehm.lingua.llm.ollama.dto.request.OllamaRequest;
import dev.rehm.lingua.llm.ollama.dto.request.OllamaRequestOption;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequest;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequestFunction;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequestParameters;
import dev.rehm.lingua.llm.ollama.dto.request.tool.OllamaToolRequestProperties;
import dev.rehm.lingua.llm.ollama.dto.response.OllamaResponse;
import dev.rehm.lingua.llm.ollama.dto.response.tool.OllamaToolCallResponse;
import dev.rehm.lingua.llm.ollama.dto.response.tool.OllamaToolResponseFunction;
import dev.rehm.lingua.tool.schema.LlmToolFunction;
import dev.rehm.lingua.tool.schema.LlmToolParameters;
import dev.rehm.lingua.tool.schema.LlmToolProperties;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class OllamaMapper {


    public static OllamaRequest fromLlmRequest(LlmRequest request){
        return new OllamaRequest(
                request.model(),
                request.messages() == null ? null : request.messages().stream().map(OllamaMapper::fromLlmConversation).toList(),
                request.tools() == null ? null : request.tools().stream().map(OllamaMapper::fromLlmToolRequest).toList(),
                request.format(),
                request.options() == null ? null :  OllamaMapper.fromLlmOption(request.options()),
                request.stream(),
                request.think(),
                request.keepAlive()
        );
    }

    public static LlmResponse fromOllamaResponse(OllamaResponse response) {
        return new LlmResponse(
                null,
                response.model(),
                OllamaMapper.fromProviderConversation(response.message()),
                response.message().toolCalls() == null ? null :  response.message().toolCalls().stream().map(OllamaMapper::fromProviderToolCall).toList(),
                response.done(),
                response.doneReason(),
                new LlmUsage(
                        response.promptEvalCount(),
                        response.evalCount(),
                        null,
                        null,
                        response.promptEvalCount()+response.evalCount()
                ),
                new LlmTiming(
                         nanosToMillis(response.promptEvalDuration()),
                         nanosToMillis(response.evalDuration()),
                         nanosToMillis(response.loadDuration()),
                         nanosToMillis(response.totalDuration())
                )
        );
    }

    public static OllamaMessage fromLlmConversation(LlmMessage llmMessage, List<LlmToolCallResponse> toolCalls){
        return new OllamaMessage(
                llmMessage.role().toLowerCase(),
                llmMessage.toolName(),
                llmMessage.content(),
                toolCalls == null ? null : toolCalls.stream().map(OllamaMapper::fromLlmToolCall).collect(Collectors.toList())
        );
    }

    public static  OllamaToolCallResponse fromLlmToolCall(LlmToolCallResponse response){
        return new OllamaToolCallResponse(
                response.type(),
                new OllamaToolResponseFunction(
                        response.index(),
                        response.name(),
                        response.arguments()
                )
        );
    }

    public static  OllamaToolRequest fromLlmToolRequest(LlmToolRequest tool) {
        return new OllamaToolRequest(
                tool.type(),
                OllamaMapper.fromLlmToolFunction(tool.function())
        );
    }

    public static LlmToolCallResponse fromProviderToolCall(OllamaToolCallResponse toolCall){
        return new LlmToolCallResponse(
                null,
                toolCall.type(),
                null,
                null,
                toolCall.function().index(),
                toolCall.function().name(),
                toolCall.function().arguments()
        );
    }

    public static  OllamaToolRequestFunction fromLlmToolFunction(LlmToolFunction tool) {
        return new OllamaToolRequestFunction(
                tool.name(),
                tool.description(),
                tool.parameters() == null ? null : OllamaMapper.fromLlmToolParameters(tool.parameters())
        );
    }

    public static LlmMessage fromProviderConversation(OllamaMessage conversation){
        return new LlmMessage(
                conversation.role().toLowerCase(),
                conversation.toolName(),
                conversation.content(),
                conversation.toolCalls() == null ? null :  conversation.toolCalls().stream().map(OllamaMapper::fromProviderToolCall).toList()
        );
    }

    public static OllamaRequestOption fromLlmOption(LlmOption option){
        return new OllamaRequestOption(
                option.numCtx(),
                option.numPredict(),
                option.temperature(),
                option.topP(),
                option.minP(),
                option.topK(),
                option.repeatPenalty()
        );
    }

    public static OllamaToolRequestParameters fromLlmToolParameters(LlmToolParameters parameters) {
        return new OllamaToolRequestParameters(
                parameters.type(),
                parameters.properties() == null ? null : parameters.properties()
                        .entrySet()
                        .stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> OllamaMapper
                                        .fromLlmToolProperties(entry.getValue())
                        )),
                parameters.required()
        );
    }

    public static OllamaToolRequestProperties fromLlmToolProperties(LlmToolProperties properties) {
        return new OllamaToolRequestProperties(
                properties.type(),
                properties.description()
        );
    }


    private static Long nanosToMillis(Long nanos) {
        return nanos == null ? null : TimeUnit.NANOSECONDS.toMillis(nanos);
    }

}
