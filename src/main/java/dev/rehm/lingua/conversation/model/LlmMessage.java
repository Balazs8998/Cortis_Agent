package dev.rehm.lingua.conversation.model;

import dev.rehm.lingua.conversation.model.interfaces.ClientMessage;

import java.util.List;

public record LlmMessage(
        String role,
        String toolName,
        String content,
        List<LlmToolCall> toolCalls
) implements ConversationItem , ClientMessage{

    public static LlmMessage fromClientMessage(ClientMessage message) {
        if (message == null) {
            return null;
        }
        return new LlmMessage(
                message.role(),
                message.toolName(),
                message.content(),
                message.toolCalls() == null
                        ? null
                        :message.toolCalls().stream().map(LlmToolCall::fromClientToolCall).toList()
        );
    }
}
