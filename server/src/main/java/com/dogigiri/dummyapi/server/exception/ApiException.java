package com.dogigiri.dummyapi.server.exception;

import org.springframework.http.HttpStatus;

/**
 * Base type for expected business errors. Carries the HTTP status the
 * {@link GlobalExceptionHandler} should return.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
