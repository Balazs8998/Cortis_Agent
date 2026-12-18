package dev.rehm.lingua.conversation.model.interfaces;


import dev.rehm.lingua.llm.ollama.dto.request.RequestTool;
import java.util.List;

public interface ClientRequest {
    String model();
    List<? extends ClientMessage> messages();
    List<RequestTool> tools();
    String format();
    ClientOption options();
    boolean stream();
    Object think();
    Integer keepAlive();
}
