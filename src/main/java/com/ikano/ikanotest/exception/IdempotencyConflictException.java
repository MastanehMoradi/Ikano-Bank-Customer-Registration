package com.ikano.ikanotest.exception;

public class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException (String message){
        super(message);
        //we can add more info about the exception here such as transaction id/idempotency ...
    }
}
