package com.ikano.ikanotest.exception;

public class RegistrationNotFoundException extends RuntimeException {
    public RegistrationNotFoundException(String message){
        super(message);
    }
}
