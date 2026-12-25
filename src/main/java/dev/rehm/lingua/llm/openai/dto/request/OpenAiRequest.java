package dev.rehm.lingua.llm.openai.dto.request;

import java.util.List;

public record OpenAiRequest(
        String model,
         List<OpenAiInput> input,
        Boolean store
) {
}
