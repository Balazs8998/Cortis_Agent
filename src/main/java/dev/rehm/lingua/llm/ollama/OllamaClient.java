package dev.rehm.lingua.llm.ollama;

import dev.rehm.lingua.common.exception.classes.ClientTimeoutException;
import dev.rehm.lingua.common.exception.classes.UnexpectedNullValueException;
import dev.rehm.lingua.core.contract.LlmProvider;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.llm.ollama.dto.request.OllamaRequest;
import dev.rehm.lingua.llm.ollama.dto.response.OllamaResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;

@Component
public class OllamaClient implements LlmProvider {

    private final RestClient client;

    public OllamaClient(RestClient client) {
        this.client = client;
    }


    @Override
    public LlmResponse sendRequest(LlmRequest llmRequest) {

        OllamaRequest request = OllamaRequest.llmRequestToClient(llmRequest);

        try {

            OllamaResponse response = client.post()
                    .uri("/api/generate")
                    .body(request)
                    .retrieve()
                    .body(OllamaResponse.class);

            if (response == null) {
                throw new UnexpectedNullValueException(
                        "sendRequest",
                        "response",
                        null,
                        "The Ollama API returned an empty response.",
                        "OLLAMA_EMPTY_RESPONSE"
                );
            }

            return  LlmResponse.clientResponseToLlm(response);
        }catch (ResourceAccessException e){
            if (e.getMostSpecificCause()
                    instanceof SocketTimeoutException) {

                throw new ClientTimeoutException(
                        "sendRequest",
                        "request",
                        null
                );
            }
            throw e;
        }
    }
}
