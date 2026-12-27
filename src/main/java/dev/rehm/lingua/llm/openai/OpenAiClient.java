package dev.rehm.lingua.llm.openai;

import dev.rehm.lingua.core.provider.config.LlmProviderName;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.core.provider.LlmProvider;
import dev.rehm.lingua.llm.openai.dto.request.OpenAiRequest;
import dev.rehm.lingua.llm.openai.dto.response.OpenAiResponse;
import dev.rehm.lingua.llm.openai.mapper.OpenAiMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("OpenAi")
public class OpenAiClient implements LlmProvider {

    private final RestClient restClient;
    private final OpenAiMapper openAiMapper;

    public OpenAiClient(@Qualifier("openAiRestClient") RestClient restClient, OpenAiMapper openAiMapper) {
        this.restClient = restClient;
        this.openAiMapper = openAiMapper;
    }

    @Override
    public LlmProviderName getProviderName() {
        return LlmProviderName.OPENAI;
    }

    @Override
    public LlmResponse sendRequest(LlmRequest llmRequest) {

        OpenAiRequest request = openAiMapper.mapToOpenAiRequest(llmRequest);

        OpenAiResponse openAiResponse =
                restClient.post()
                        .uri("/responses")
                        .body(request)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(OpenAiResponse.class);

        validateResponse(openAiResponse);

        return openAiMapper.fromOpenAiResponse(openAiResponse);

    }

    private void validateResponse(OpenAiResponse openAiResponse) {

         if (openAiResponse == null) {
             throw new IllegalArgumentException("OpenAiResponse cannot be null");
         }
         if ((openAiResponse.output() == null)){
             throw new IllegalArgumentException("OpenAiResponse output cannot be null");
         }
          if ((openAiResponse.output().isEmpty())){
              throw new IllegalArgumentException("OpenAiResponse output cannot be empty");
          }
    }
}
