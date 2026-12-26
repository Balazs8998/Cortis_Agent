package dev.rehm.lingua.core.dto.item;

public sealed interface LlmItem
        permits LlmMessage, LlmReasoning,  LlmSummary, LlmToolCallResponse
{
}
