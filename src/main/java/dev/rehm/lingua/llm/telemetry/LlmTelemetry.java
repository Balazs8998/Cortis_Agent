package dev.rehm.lingua.llm.telemetry;

import java.util.ArrayList;
import java.util.List;

public class LlmTelemetry {

   private boolean complete;
   private List<LlmTelemetryCall>  calls;

    public LlmTelemetry(boolean complete) {
        this.complete = complete;
        this.calls = new ArrayList<>();
    }

    public boolean isComplete() {
        return complete;
    }

    public List<LlmTelemetryCall> getCalls() {
        return List.copyOf(calls);
    }

     public void addCall(LlmTelemetryCall call) {
        this.calls.add(call);
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

}
