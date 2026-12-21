package dev.rehm.lingua.llm.telemetry;

import java.math.BigDecimal;

public record LlmTelemetryCost(
        BigDecimal amount,
        LlmTelemetryCurrency currency

) {
}
