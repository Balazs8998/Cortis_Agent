package dev.rehm.lingua.conversation.model.interfaces;

import java.util.Map;

public interface ClientToolCall {
    String type();
    Integer index();
    String name();
    Map<String, Object> arguments();
}
