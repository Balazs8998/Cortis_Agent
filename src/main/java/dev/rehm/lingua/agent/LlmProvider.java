package dev.rehm.lingua.agent;

import dev.rehm.lingua.conversation.model.LlmRequest;
import dev.rehm.lingua.conversation.model.interfaces.ClientResponse;

public interface LlmProvider {

    ClientResponse sendRequest(LlmRequest request);
}
