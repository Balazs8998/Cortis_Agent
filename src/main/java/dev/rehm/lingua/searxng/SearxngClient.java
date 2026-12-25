package dev.rehm.lingua.searxng;

import dev.rehm.lingua.common.exception.classes.SearxngResponseNullException;
import dev.rehm.lingua.common.exception.classes.SearxngTimeOutException;
import dev.rehm.lingua.core.dto.request.WebSearchRequest;
import dev.rehm.lingua.core.dto.response.WebSearchResponse;
import dev.rehm.lingua.core.dto.response.WebSearchResult;
import dev.rehm.lingua.core.provider.SearchProvider;
import dev.rehm.lingua.searxng.dto.SearxngRequest;
import dev.rehm.lingua.searxng.dto.SearxngResponse;
import dev.rehm.lingua.searxng.dto.SearxngResult;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

@Component
public class SearxngClient implements SearchProvider {

    private final RestClient client;

    public SearxngClient(@Qualifier("searxngRestClient")RestClient client) {
        this.client = client;
    }

    @Override
    public WebSearchResponse sendMessageToClient(WebSearchRequest request) {

        SearxngRequest searxngRequest = new SearxngRequest(request.query());


        try {
            SearxngResponse response =
                    client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", searxngRequest.query())
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .body(SearxngResponse.class);

             validateResponse(response);

            return  toWebSearchResponse(response, request);

        } catch (ResourceAccessException e) {

            if (e.getMostSpecificCause()
                    instanceof SocketTimeoutException) {

                throw new SearxngTimeOutException(
                        "sendMessageToClient",
                        "searxngUrl",
                        "/search"
                );
            }

            throw e;
        }
    }

    private void  validateResponse(SearxngResponse response){
        if (response == null) {
            throw new SearxngResponseNullException(
                    "sendMessageToClient",
                    "response",
                    null
            );
        }

        if (response.results() == null){
            throw new SearxngResponseNullException(
                    "sendMessageToClient",
                    "response.results()",
                    null
            );
        }
    }

    private WebSearchResponse toWebSearchResponse(SearxngResponse response,  WebSearchRequest request){

        List<WebSearchResult> results = new ArrayList<>();
        int count = Math.min(request.limit(), response.results().size());

        for (int i = 0; i < count; i++) {
            SearxngResult searxngResult = response.results().get(i);
            results.add(new WebSearchResult(
                    searxngResult.title(),
                    searxngResult.url(),
                    searxngResult.content(),
                    searxngResult.engine(),
                    searxngResult.score(),
                    searxngResult.publishedDate()
            ));
        }


        return  new WebSearchResponse(request.query(),results );
    }
}
