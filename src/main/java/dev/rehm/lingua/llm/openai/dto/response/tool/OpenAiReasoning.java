package dev.rehm.lingua.llm.openai.dto.response.tool;

import dev.rehm.lingua.llm.openai.dto.response.OpenAiOutput;

import java.util.List;

public record OpenAiReasoning(
        String id,
        String type,
        List<OpenAiSummary> summary
)implements OpenAiOutput {
}
