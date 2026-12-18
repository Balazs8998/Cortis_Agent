package dev.rehm.lingua.conversation.model.interfaces;

public interface ClientOption {

    Integer numCtx();
    Integer numPredict();
    Double temperature();
    Double topP();
    Double minP();
    Integer topK();
    Double repeatPenalty();
}
