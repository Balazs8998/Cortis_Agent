package dev.rehm.lingua.tool.tools;

import dev.rehm.lingua.tool.AgentTool;
import dev.rehm.lingua.tool.ArgumentHandler;
import dev.rehm.lingua.tool.schema.LlmToolFunction;
import dev.rehm.lingua.tool.schema.LlmToolParameters;
import dev.rehm.lingua.tool.schema.LlmToolProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class Add implements AgentTool {


    private final ArgumentHandler argumentHandler;

    public Add(ArgumentHandler argumentHandler) {
        this.argumentHandler = argumentHandler;
    }

    @Override
    public LlmToolFunction definition() {

        LlmToolProperties firstProperties = new LlmToolProperties(
                "number",
                "The first operand of the addition operation."
        );

        LlmToolProperties secondProperies = new LlmToolProperties(
                "number",
                "The second operand of the addition operation."
        );

        LlmToolParameters parameters = new LlmToolParameters(
                "object",
                new HashMap<>(Map.of("a", firstProperties, "b", secondProperies)),
                new ArrayList<>(List.of("a","b"))
        );

        LlmToolFunction function = new LlmToolFunction(
                "add",
                "Adds the numeric parameters 'a' and 'b' and returns their sum.",
                parameters
        );

        return function;
    }

    @Override
    public Object execute(Map<String, Object> arguments) {

        double a = argumentHandler.getArgument(definition(),"add","a",arguments.get("a"),Double.class);
        double b = argumentHandler.getArgument(definition(),"add","b",arguments.get("b"),Double.class);
        return a + b;
    }
}
