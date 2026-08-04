package com.ikano.ikanotest.domain.rules;

import com.ikano.ikanotest.domain.RegistrationContext;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class AddressRule implements ValidationRule{

    @Override
    public void validate(RegistrationContext context) {

        //call required APIs to validate the address

        var individualInformation = context.getIndividualInformation();

        if (individualInformation == null) {
            throw new ValidationException("Individual information is required.");
        }

        String personalNumber = individualInformation.personalNumber();

        if (personalNumber == null || personalNumber.isBlank()) {
            throw new ValidationException("Personal number is required.");
        }

        if (!personalNumber.matches("\\d{8}-\\d{4}")) {
            throw new ValidationException("Invalid personal number.");
        }

        if(personalNumber.endsWith("0")){
            throw new ValidationException("Invalid personal number.");
        }
    }
}
