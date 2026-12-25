package dev.rehm.lingua.llm.openai.dto.response.tool;

import dev.rehm.lingua.llm.openai.dto.response.OpenAiOutput;

public record OpenAiToolReasoning(
        String id,
        String type,
        OpenAiToolSummary summary
)implements OpenAiOutput {
}
