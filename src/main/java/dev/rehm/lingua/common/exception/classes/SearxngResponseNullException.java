package dev.rehm.lingua.common.exception.classes;

import dev.rehm.lingua.common.exception.BaseException;

public class SearxngResponseNullException extends BaseException {

    public SearxngResponseNullException(
            String functionName,
            String fieldName,
            Object value
    ) {
        super(
                functionName,
                fieldName,
                value,
                "Web search failed: SearXNG returned a null response or a missing required field.",
                "SEARXNG_RESPONSE_NULL"
        );
    }
}