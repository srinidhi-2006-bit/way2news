package com.way2news.exception;

import org.springframework.http.HttpStatus;

/** Business / validation error that is converted to a JSON (or error-page) response. */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
