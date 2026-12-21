package dev.rehm.lingua.core.dto;

import dev.rehm.lingua.core.dto.response.LlmToolCallResponse;
import java.util.List;

public record LlmMessage(
        String role,
        String toolName,
        String content,
        List<LlmToolCallResponse> toolCalls
)  {


}
