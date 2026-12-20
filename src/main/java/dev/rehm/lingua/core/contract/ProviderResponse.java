package dev.rehm.lingua.core.contract;

public interface ProviderResponse {
    String model();
    ProviderMessage message();
    boolean done();
    String doneReason();
    Integer evalCount();
    Long promptEvalCount();
    Long evalDuration();

}
