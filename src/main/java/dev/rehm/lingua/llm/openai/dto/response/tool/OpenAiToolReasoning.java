package dev.rehm.lingua.llm.openai.dto.response.tool;

import dev.rehm.lingua.llm.openai.dto.response.OpenAiOutput;

import java.util.List;

public record OpenAiToolReasoning(
        String id,
        String type,
        List<OpenAiToolSummary> summary
)implements OpenAiOutput {
}
