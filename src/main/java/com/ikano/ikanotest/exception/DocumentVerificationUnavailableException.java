package com.ikano.ikanotest.exception;

public class DocumentVerificationUnavailableException extends RuntimeException {

    public DocumentVerificationUnavailableException(String message) {
        super(message);
    }

    public DocumentVerificationUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
