package dev.rehm.lingua.core.contract;



import java.util.List;

public interface ProviderConversation {
    String role();
    String toolName();
    String content();
    List<? extends ProviderToolCallResponse> toolCalls();
}
