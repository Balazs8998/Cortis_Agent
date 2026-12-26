package dev.rehm.lingua.llm.factory;

import dev.rehm.lingua.common.util.JsonMapperUtil;
import dev.rehm.lingua.core.dto.item.LlmMessage;
import dev.rehm.lingua.core.dto.item.LlmToolCallResponse;
import dev.rehm.lingua.llm.Role;

import java.util.List;
import java.util.Locale;

public class MessageFactory {

    public static LlmMessage  createUserMessage(String content) {
        return new LlmMessage(Role.USER.name().toLowerCase(Locale.ROOT),null, content, null);
    }

    public static  LlmMessage createToolMessage(String toolName, Object result) {
        String json = JsonMapperUtil.toJson(result);

        return new LlmMessage(Role.TOOL.name().toLowerCase(Locale.ROOT), toolName, json, null);
    }

    public static LlmMessage createAssistantMessage(String content, List< LlmToolCallResponse> toolCalls){
        return new LlmMessage(Role.ASSISTANT.name().toLowerCase(Locale.ROOT),null, content, toolCalls);
    }

    public static LlmMessage  createSystemMessage(String content) {
        return new LlmMessage(Role.SYSTEM.name().toLowerCase(Locale.ROOT),null, content, null);
    }


}
