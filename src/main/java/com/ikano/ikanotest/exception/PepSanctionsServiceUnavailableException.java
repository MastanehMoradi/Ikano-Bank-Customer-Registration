package com.ikano.ikanotest.exception;

public class PepSanctionsServiceUnavailableException extends RuntimeException {

    public PepSanctionsServiceUnavailableException(String message) {
        super(message);
    }

    public PepSanctionsServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
