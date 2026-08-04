package com.ikano.ikanotest.api;

import com.ikano.ikanotest.exception.IdempotencyConflictException;
import com.ikano.ikanotest.exception.InvalidRegistrationStateException;
import com.ikano.ikanotest.exception.RegistrationNotFoundException;
import com.ikano.ikanotest.exception.DocumentVerificationUnavailableException;
import com.ikano.ikanotest.exception.PepSanctionsServiceUnavailableException;
import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(assignableTypes = RegistrationController.class)
public class RegistrationExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> handleValidationException(ValidationException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(RegistrationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> handleRegistrationNotFound(RegistrationNotFoundException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> handleIdempotencyConflict(IdempotencyConflictException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(InvalidRegistrationStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> handleInvalidRegistrationState(InvalidRegistrationStateException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(DocumentVerificationUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    Map<String, String> handleDocumentVerificationUnavailable(
            DocumentVerificationUnavailableException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(PepSanctionsServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    Map<String, String> handlePepSanctionsServiceUnavailable(
            PepSanctionsServiceUnavailableException exception) {
        return Map.of("message", exception.getMessage());
    }
}
