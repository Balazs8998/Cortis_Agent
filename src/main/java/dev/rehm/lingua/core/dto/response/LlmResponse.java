package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;

import java.util.List;

public record LlmResponse(
        String id,
        String model,
        LlmMessage message,
        List<LlmToolCallResponse> toolCalls,
        boolean done,
        String doneReason,
         LlmUsage usage,
        LlmTiming timing

) {

}
