package dev.rehm.lingua.llm.factory;

import dev.rehm.lingua.common.util.JsonMapperUtil;
import dev.rehm.lingua.core.dto.LlmMessage;
import dev.rehm.lingua.core.dto.response.LlmToolCallResponse;
import dev.rehm.lingua.llm.Role;

import java.util.List;

public class MessageFactory {

    public static LlmMessage  createUserMessage(String content) {
        return new LlmMessage(Role.USER,null, content, null);
    }

    public static  LlmMessage createToolMessageWithoutToolCall(String toolName, Object result) {
        String json = JsonMapperUtil.toJson(result);

        return new LlmMessage(Role.TOOL, toolName, json, null);
    }

    public static  LlmMessage createToolMessageWithToolCall(String toolName, Object result,List<LlmToolCallResponse> toolcalls) {
        String json = JsonMapperUtil.toJson(result);

        return new LlmMessage(Role.TOOL, toolName, json, toolcalls);
    }

    public static LlmMessage  createSystemMessage(String content) {
        return new LlmMessage(Role.SYSTEM,null, content, null);
    }


}
