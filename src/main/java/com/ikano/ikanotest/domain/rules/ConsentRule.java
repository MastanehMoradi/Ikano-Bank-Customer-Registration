package com.ikano.ikanotest.domain.rules;

import com.ikano.ikanotest.client.PepSanctionsClient;
import com.ikano.ikanotest.client.PepSanctionsVerificationResult;
import com.ikano.ikanotest.domain.IndividualInformation;
import com.ikano.ikanotest.domain.RegistrationContext;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class ConsentRule implements ValidationRule {

    private final PepSanctionsClient pepSanctionsClient;

    public ConsentRule(PepSanctionsClient pepSanctionsClient) {
        this.pepSanctionsClient = pepSanctionsClient;
    }

    @Override
    public void validate(RegistrationContext context) {
        IndividualInformation individualInformation = context.getIndividualInformation();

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

        PepSanctionsVerificationResult result =
                pepSanctionsClient.verify(individualInformation);

        if (!result.clear()) {
            throw new ValidationException(
                    "PEP/sanctions screening rejected the customer: " + result.reason());
        }
    }
}
