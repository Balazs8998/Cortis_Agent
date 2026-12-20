package dev.rehm.lingua.core.contract;



import dev.rehm.lingua.llm.Role;

import java.util.List;

public interface ProviderMessage {
    Role role();
    String toolName();
    String content();
    List<? extends ProviderToolCallResponse> toolCalls();
}
