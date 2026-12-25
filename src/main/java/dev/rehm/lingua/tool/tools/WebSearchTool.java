package dev.rehm.lingua.tool.tools;

import dev.rehm.lingua.core.dto.request.WebSearchRequest;
import dev.rehm.lingua.core.provider.SearchProvider;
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
public class WebSearchTool implements AgentTool {

    private final ArgumentHandler argumentHandler;
    private final SearchProvider searchProvider;

    public WebSearchTool(ArgumentHandler argumentHandler, SearchProvider searchProvider) {
        this.argumentHandler = argumentHandler;
        this.searchProvider = searchProvider;
    }


    @Override
    public LlmToolFunction definition() {
        LlmToolProperties firstProperties = new LlmToolProperties(
                 "string",
                 "The search query to perform."
        );

        LlmToolProperties secondProperties = new LlmToolProperties(
                "integer",
                "The maximum number of search results to return."
        );

        LlmToolParameters parameters = new LlmToolParameters(
                "object",
                new HashMap<>(Map.of("query", firstProperties, "limit", secondProperties)),
                new ArrayList<>(List.of("query", "limit"))
        );

        LlmToolFunction function = new LlmToolFunction(
                "web_search",
                "Searches the web for information and returns relevant search results.",
                parameters
        );
        return function;
    }


    @Override
    public Object execute(Map<String, Object> arguments) {

        String query = argumentHandler.getArgument(definition(), "web_search", "query", arguments.get("query"), String.class);
         Integer limit = argumentHandler.getArgument(definition(), "web_search", "limit", arguments.get("limit"), Integer.class);

          if (limit == null) {
              limit = 10;
          }

        WebSearchRequest request = new WebSearchRequest(query,limit);

        return searchProvider.sendMessageToClient(request);
    }
}
