package com.example.llmgateway.common;

import org.springframework.http.HttpStatus;

public class GatewayException extends RuntimeException {
    private final String code;
    private final HttpStatus status;

    public GatewayException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String code() {
        return code;
    }

    public HttpStatus status() {
        return status;
    }
}
