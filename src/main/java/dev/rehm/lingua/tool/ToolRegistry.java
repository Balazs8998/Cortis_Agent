package dev.rehm.lingua.tool;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ToolRegistry {

    private final Map<String, AgentTool> toolregistry = new HashMap<>();


    public ToolRegistry(List<AgentTool> tools) {
        for (AgentTool tool : tools) {

            if (toolregistry.containsKey(tool.definition().name())){
                throw  new IllegalArgumentException("Tool with name " + tool.definition().name() + " already exists");
            }
            toolregistry.put(tool.definition().name(), tool);
        }
    }

    public AgentTool getTool(String toolName){
        return toolregistry.get(toolName);
    }

    public Map<String, AgentTool> getToolregistry() {

        return Map.copyOf( toolregistry );
    }
}
