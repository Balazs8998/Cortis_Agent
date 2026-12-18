package dev.rehm.lingua.conversation.model.interfaces;

public interface ClientResponse {
    String model();
    ClientMessage message();
    boolean done();
    String doneReason();
    Integer evalCount();
    Long promptEvalCount();
    Long evalDuration();
}
