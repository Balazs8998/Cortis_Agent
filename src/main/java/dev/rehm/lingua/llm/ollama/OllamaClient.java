package dev.rehm.lingua.llm.ollama;

import dev.rehm.lingua.common.exception.classes.ClientTimeoutException;
import dev.rehm.lingua.common.exception.classes.UnexpectedNullValueException;
import dev.rehm.lingua.common.exception.classes.UnexpectedValueException;
import dev.rehm.lingua.core.provider.config.LlmProviderName;
import dev.rehm.lingua.core.provider.LlmProvider;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;
import dev.rehm.lingua.llm.ollama.dto.request.OllamaRequest;
import dev.rehm.lingua.llm.ollama.dto.response.OllamaResponse;
import dev.rehm.lingua.llm.ollama.mapper.OllamaMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;


@Component("Ollama")
public class OllamaClient implements LlmProvider {

    private final RestClient client;

    public OllamaClient(@Qualifier("ollamaRestClient") RestClient client) {
        this.client = client;
    }

    @Override
    public LlmProviderName getProviderName() {
        return LlmProviderName.OLLAMA;
    }

    @Override
    public LlmResponse sendRequest(LlmRequest llmRequest) {

        OllamaRequest request = OllamaMapper.fromLlmRequest(llmRequest);

        try {

            OllamaResponse response = client.post()
                    .uri("/api/chat")
                    .body(request)
                    .retrieve()
                    .body(OllamaResponse.class);

            validateResponse(response);

            return OllamaMapper.fromOllamaResponse(response);
        } catch (ResourceAccessException e) {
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

    private void validateResponse(OllamaResponse response) {
        if (response == null) {
            throw new UnexpectedNullValueException(
                    "validateResponse",
                    "response",
                    null,
                    "The Ollama API returned an empty response.",
                    "OLLAMA_EMPTY_RESPONSE"
            );
        }
        if (response.message() == null) {
            throw new UnexpectedNullValueException(
                    "validateResponse",
                    "response",
                    null,
                    "The Ollama API returned an empty message.",
                    "OLLAMA_EMPTY_MESSAGE"
            );
        }
        if ((response.message().role() == null
                || !response.message().role().equalsIgnoreCase("assistant"))) {
            throw new UnexpectedValueException(
                    "validateResponse",
                    "response",
                    response.message().role(),
                    "The Ollama API returned a message with an unexpected role.",
                    "OLLAMA_UNEXPECTED_ROLE"
            );
        }
    }
}
