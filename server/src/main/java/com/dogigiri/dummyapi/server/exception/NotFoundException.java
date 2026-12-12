package com.dogigiri.dummyapi.server.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends ApiException {

    public NotFoundException(String what, long id) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", what + " with id " + id + " was not found");
    }
}
