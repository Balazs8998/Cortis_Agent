package dev.rehm.lingua.llm.openai;

import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.provider.LlmProvider;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiRequest;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiResponse;
import dev.rehm.lingua.llm.openai.mapper.OpenAiMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OpenAiClient implements LlmProvider {

    private final RestClient restClient;

    public OpenAiClient(@Qualifier("openAiRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public LlmResponse sendRequest(LlmRequest llmRequest) {

        OpenAiRequest request = OpenAiMapper.mapToOpenAiRequest(llmRequest);

        OpenAiResponse openAiResponse =
                restClient.post()
                        .uri("/responses")
                        .body(request)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(OpenAiResponse.class);

        return null;
    }
}
