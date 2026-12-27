package dev.rehm.lingua.llm.openai.mapper;

import dev.rehm.lingua.core.dto.response.LlmError;

public record CompletionStatus(
        boolean done,
        String doneReason,
        LlmError error
) {
}
