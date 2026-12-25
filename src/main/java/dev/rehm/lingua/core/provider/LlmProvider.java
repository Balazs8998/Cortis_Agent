package dev.rehm.lingua.core.provider;

import dev.rehm.lingua.core.provider.config.LlmProviderName;
import dev.rehm.lingua.core.dto.request.LlmRequest;
import dev.rehm.lingua.core.dto.response.LlmResponse;

public interface LlmProvider {

    LlmResponse sendRequest(LlmRequest request);

    LlmProviderName getProviderName() ;

}
