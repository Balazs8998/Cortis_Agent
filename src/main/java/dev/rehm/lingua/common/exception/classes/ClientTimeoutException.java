package dev.rehm.lingua.common.exception.classes;

import dev.rehm.lingua.common.exception.BaseException;

public class ClientTimeoutException extends BaseException {

    public ClientTimeoutException(
            String functionName,
            String fieldName,
            Object value
    ) {
        super(
                functionName,
                fieldName,
                value,
                "Client request failed: The request timed out.",
                "CLIENT_TIMEOUT"
        );
    }
}