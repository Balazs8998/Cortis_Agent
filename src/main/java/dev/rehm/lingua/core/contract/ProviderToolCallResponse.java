package dev.rehm.lingua.core.contract;

import java.util.Map;

public interface ProviderToolCallResponse {
    String type();
    Integer index();
    String name();
    Map<String, Object> arguments();
}
