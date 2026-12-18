package dev.rehm.lingua.conversation.model.interfaces;


import java.util.List;

public interface ClientMessage {
    String role();
    String toolName();
    String content();
    List<? extends ClientToolCall> toolCalls ();

}
