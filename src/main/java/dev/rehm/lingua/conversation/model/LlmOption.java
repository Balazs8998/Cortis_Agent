package dev.rehm.lingua.conversation.model;

import dev.rehm.lingua.conversation.model.interfaces.ClientOption;

public record LlmOption(
        Integer numCtx,
        Integer numPredict,
        Double temperature,
        Double topP,
        Double minP,
        Integer topK,
        Double repeatPenalty
) implements ClientOption{

}
