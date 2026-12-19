package dev.rehm.lingua.tool;

import dev.rehm.lingua.tool.schema.ToolFunction;

import java.util.Map;

public interface AgentTool {

    ToolFunction definition();
    Object execute(Map<String, Object> arguments);
}
