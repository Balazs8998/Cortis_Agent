package dev.rehm.lingua.core.contract;

import java.util.List;

public interface ProviderMessage {
    String role();
    String toolName();
    String content();
    List<? extends ProviderToolCallResponse> toolCalls();
}
