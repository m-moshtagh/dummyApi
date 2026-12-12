package com.dogigiri.dummyapi.server.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiException {

    public BadRequestException(String message, String code) {
        super(HttpStatus.BAD_REQUEST, code, message);
    }
}
