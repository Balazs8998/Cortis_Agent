package dev.rehm.lingua.core.dto.item;

import dev.rehm.lingua.core.dto.response.LlmSummary;

public sealed interface LlmItem
        permits LlmMessage, LlmReasoning, LlmToolCallResponse
{
}
