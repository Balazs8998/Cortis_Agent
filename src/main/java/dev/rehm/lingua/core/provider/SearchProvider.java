package dev.rehm.lingua.core.provider;




import dev.rehm.lingua.core.dto.request.WebSearchRequest;
import dev.rehm.lingua.core.dto.response.WebSearchResponse;

public interface SearchProvider {

    WebSearchResponse sendMessageToClient(WebSearchRequest request);

}