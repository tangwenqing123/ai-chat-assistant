package com.example.aichatassistant.exception;

public class BadRequestException extends CustomException {

    public BadRequestException(String message) {
        super("BAD_REQUEST", message);
    }

    public BadRequestException(String message, Throwable cause) {
        super("BAD_REQUEST", message, cause);
    }
}