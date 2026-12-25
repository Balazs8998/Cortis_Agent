package dev.rehm.lingua.llm.openai.dto.request;

import dev.rehm.lingua.llm.openai.dto.request.tool.OpenAiTool;

import java.util.List;

public record OpenAiRequest(
        String model,
        List<OpenAiInput> input,
        List<OpenAiTool> tools,
        Boolean store
) {
}
