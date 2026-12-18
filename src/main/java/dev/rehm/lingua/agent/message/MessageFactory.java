package dev.rehm.lingua.agent.message;

import dev.rehm.lingua.common.util.JsonMapperUtil;
import dev.rehm.lingua.conversation.model.LlmMessage;
import dev.rehm.lingua.llm.ollama.dto.OllamaMessageDto;
import jakarta.validation.constraints.NotNull;



public class MessageFactory {


    public static @NotNull LlmMessage createUserMessageDto(String userMessage) {
        return new LlmMessage("user", null, userMessage, null);
    }

    public static @NotNull LlmMessage createSystemMessageDto(String systemMessage) {
        return new LlmMessage("system", null, systemMessage, null);
    }

    public static @NotNull LlmMessage createToolMessageDto(String toolName, Object result) {
        String json = JsonMapperUtil.toJson(result);

        return new LlmMessage("tool", toolName, json, null);
    }


}
