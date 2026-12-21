package dev.rehm.lingua.core.dto.response;

import java.util.Map;

public record LlmToolCallResponse(
        String type,
        Integer index,
        String name,
        Map<String, Object> arguments

)  {

}
