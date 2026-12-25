package dev.rehm.lingua.core.execution;

import dev.rehm.lingua.common.exception.classes.IterationValueException;
import dev.rehm.lingua.common.exception.classes.ToolBudgetException;

public class AgentExecutionBudget {


    private int remainingIterations;
    private int remainingToolCall;
    private int iterations;

    public AgentExecutionBudget(int remainingIterations, int remainingToolCall) {
        this.remainingToolCall = remainingToolCall < 0 ? 4 : remainingToolCall;
        this.remainingIterations = remainingIterations <= 0 ? 6 : remainingIterations;
        this.iterations = 0;
    }

    public AgentExecutionBudget(int remainingToolCall) {
        this.remainingToolCall = remainingToolCall < 0 ? 4 : remainingToolCall;
        this.remainingIterations = remainingToolCall <= 0 ? 6 : remainingToolCall + 2;
        this.iterations = 0;
    }



    public boolean isIterationLimitReached(){
        return remainingIterations <= 0;
    }

    public void decrementRemainingIterations() {

        if (remainingIterations <= 0) {
            throw new IterationValueException(
                    "loopStep",
                    "remainingIterations",
                    remainingIterations
            );
        }

        this.remainingIterations--;
        this.iterations++;
    }

    public int reserveBudget(int requestedToolCalls) {

        if (requestedToolCalls < 0) {
            throw new ToolBudgetException(
                    "reserveBudget",
                    "requestedToolCalls",
                    requestedToolCalls
            );
        }

        int approved = Math.min(
                requestedToolCalls,
                remainingToolCall
        );

        remainingToolCall -= approved;

        return approved;
    }

    public int getRemainingToolCall() {
        return remainingToolCall;
    }

    public int getRemainingIterations() {
        return remainingIterations;
    }

    public int getIterations() {
        return iterations;
    }


}