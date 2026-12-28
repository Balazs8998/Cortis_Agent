package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.item.LlmItem;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.item.LlmReasoning;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.llm.factory.MessageFactory;

import java.util.List;

public record LlmResponse(
        String id,
        String model,
        boolean done,
        String doneReason,
        LlmMessage message,
        LlmError error,
        List<LlmReasoning> reasoning,
        LlmUsage usage,
        LlmTiming timing
) {

}
