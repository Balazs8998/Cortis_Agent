package dev.rehm.lingua.core.contract;

import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;

public interface LlmProvider {

    LlmResponse sendRequest(LlmRequest request);
}
