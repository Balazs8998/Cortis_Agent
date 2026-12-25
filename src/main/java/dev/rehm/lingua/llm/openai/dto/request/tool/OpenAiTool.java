package dev.rehm.lingua.llm.openai.dto.request.tool;

public record OpenAiTool(
         String type,
         String name,
         String description,
         OpenAiParameters parameters,
         boolean strict
) {
}
