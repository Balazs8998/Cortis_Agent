package dev.rehm.lingua.tool;

import dev.rehm.lingua.tool.schema.LlmToolFunction;

import java.util.Map;

public interface AgentTool {

    LlmToolFunction definition();
    Object execute(Map<String, Object> arguments);
}
