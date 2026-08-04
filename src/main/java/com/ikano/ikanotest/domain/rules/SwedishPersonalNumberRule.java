package com.ikano.ikanotest.domain.rules;

import com.ikano.ikanotest.domain.IndividualInformation;
import com.ikano.ikanotest.domain.RegistrationContext;

import jakarta.validation.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class SwedishPersonalNumberRule implements ValidationRule {

    @Override
    public void validate(RegistrationContext context) {

        if (!context.isIndividual()) {
            throw new ValidationException(
                    "Swedish personal number rule only supports individuals");
        }

        IndividualInformation information =
                context.getIndividualInformation();

        if (information == null) {
            throw new ValidationException(
                    "Individual information has not been provided");
        }

        String personalNumber = information.personalNumber();

        if (personalNumber == null || personalNumber.isBlank()) {
            throw new ValidationException(
                    "Swedish personal number is required");
        }

        if (!personalNumber.matches("\\d{8}-?\\d{4}")) {
            throw new ValidationException(
                    "Swedish personal number has an invalid format");
        }
    }
}