package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.item.LlmItem;

import java.util.List;

public record LlmResponse(
        String id,
        String model,
        List<LlmItem> items,
        boolean done,
        String doneReason,
         LlmUsage usage,
        LlmTiming timing

) {

}
