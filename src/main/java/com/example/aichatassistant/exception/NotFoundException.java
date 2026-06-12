package com.example.aichatassistant.exception;

public class NotFoundException extends CustomException {

    public NotFoundException(String message) {
        super("NOT_FOUND", message);
    }

    public NotFoundException(String message, Throwable cause) {
        super("NOT_FOUND", message, cause);
    }
}