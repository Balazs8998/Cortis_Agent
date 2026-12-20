package dev.rehm.lingua.llm.factory;

import dev.rehm.lingua.core.dto.LlmMessage;
import dev.rehm.lingua.core.dto.request.LlmOption;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.request.LlmToolRequest;
import dev.rehm.lingua.llm.LlmProfile;
import dev.rehm.lingua.tool.AgentTool;
import dev.rehm.lingua.tool.ToolRegistry;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class RequestFactory {


    private final ToolRegistry toolRegistry;
    private final LlmMessage systemMessage;

    public RequestFactory( ToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
        this.systemMessage = MessageFactory.createSystemMessage(PromptFactory.buildSystemPrompt());
    }


    public LlmRequest createRequestWithoutTool(List<LlmMessage> messages, LlmProfile llmProfile) {

        List<LlmMessage> messageDtos = new ArrayList<>();
        messageDtos.add(systemMessage);
        messageDtos.addAll(messages);
        LlmOption options =
                new LlmOption(llmProfile.getNumCtx(),
                        llmProfile.getNumPredict(),
                        llmProfile.getTemperature(),
                        llmProfile.getTopP(),
                        llmProfile.getMinP(),
                        llmProfile.getTopK(),
                        llmProfile.getRepeatPenalty());

        return new LlmRequest(llmProfile.getModel(), messageDtos, new ArrayList<>(), null, options, false, llmProfile.isThink(), -1);
    }


    public LlmRequest createRequestWithTool(List<LlmMessage> messages, LlmProfile llmProfile) {
        LlmRequest request = createRequestWithoutTool(messages, llmProfile);
        request.tools().addAll(addToolsToRequest());

        return request;

    }

    private List<LlmToolRequest> addToolsToRequest() {
        Map<String, AgentTool> toolRequestFunctionMap = Map.copyOf(toolRegistry.getToolregistry());
        List<LlmToolRequest> requestTools = new ArrayList<>();

        for (Map.Entry<String, AgentTool> entry : toolRequestFunctionMap.entrySet()) {
            requestTools.add(new LlmToolRequest("function", entry.getValue().definition()));
        }

        return requestTools;
    }

}