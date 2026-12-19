package dev.rehm.lingua.core.dto.request;

public record LlmOption(
        Integer numCtx,
        Integer numPredict,
        Double temperature,
        Double topP,
        Double minP,
        Integer topK,
        Double repeatPenalty
) {
}
