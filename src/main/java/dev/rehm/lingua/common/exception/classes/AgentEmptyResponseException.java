package dev.rehm.lingua.common.exception.classes;

import dev.rehm.lingua.common.exception.BaseException;

public class AgentEmptyResponseException extends BaseException {

    public AgentEmptyResponseException(
            String functionName,
            String fieldName,
            Object value
    ) {
        super(
                functionName,
                fieldName,
                value,
                "Agent execution failed: LLM returned neither content nor tool calls after retry.",
                "AGENT_EMPTY_RESPONSE"
        );
    }
}