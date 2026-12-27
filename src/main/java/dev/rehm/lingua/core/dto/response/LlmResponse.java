package dev.rehm.lingua.core.dto.response;

import dev.rehm.lingua.core.dto.item.LlmItem;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.llm.factory.MessageFactory;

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

    // TODO: Refactor LlmResponse back to a single LlmMessage structure.
// Remove the LlmItem abstraction and move message merging into OpenAiMapper.
// Finalize OpenAiMapper and preserve original provider responses separately.
// Simplify agent processing by eliminating unnecessary message conversions
// between LlmResponse and AgentService.

    public LlmMessage mergeMessages() {
        StringBuilder messageBuilder = new StringBuilder();

        List<LlmMessage> llmMessages = items.stream()
                .filter(LlmMessage.class::isInstance)
                .map(LlmMessage.class::cast).toList();

        List<LlmToolCallResponse> toolCalls = llmMessages.getFirst().toolCalls();

        for (LlmMessage message : llmMessages) {
            if (message.content() != null) {
                messageBuilder.append(message.content()).append("\n");
            }
        }

        return MessageFactory.createAssistantMessage(messageBuilder.toString(), toolCalls);
    }

}
