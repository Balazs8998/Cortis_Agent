package dev.rehm.lingua.llm.ollama;

import dev.rehm.lingua.agent.LlmProvider;
import dev.rehm.lingua.conversation.model.LlmRequest;
import dev.rehm.lingua.conversation.model.interfaces.ClientResponse;
import dev.rehm.lingua.llm.client.ClientInterface;
import dev.rehm.lingua.llm.ollama.dto.request.OllamaChatRequest;
import dev.rehm.lingua.llm.ollama.dto.response.OllamaChatResponse;
import org.springframework.stereotype.Service;



@Service
public class OllamaService implements LlmProvider {

    private final ClientInterface<OllamaChatRequest,OllamaChatResponse> client;


    public OllamaService(ClientInterface<OllamaChatRequest,OllamaChatResponse> client) {
        this.client = client;

    }

    @Override
    public OllamaChatResponse sendRequest(LlmRequest request) {

        OllamaChatRequest ollamaChatRequest  = OllamaChatRequest.fromLlmRequest(request);

        return client.sendMessageToClient(ollamaChatRequest);
    }
}
