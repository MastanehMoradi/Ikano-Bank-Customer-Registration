package com.ikano.ikanotest.domain.rules;

import com.ikano.ikanotest.api.dto.DocumentInfoDto;
import com.ikano.ikanotest.integration.DocumentVerificationClient;
import com.ikano.ikanotest.integration.DocumentVerificationResult;
import com.ikano.ikanotest.domain.RegistrationContext;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class DocumentRule implements ValidationRule {

    private final DocumentVerificationClient verificationClient;

    public DocumentRule(DocumentVerificationClient verificationClient) {
        this.verificationClient = verificationClient;
    }

    @Override
    public void validate(RegistrationContext context) {
        if (context.getDocuments().isEmpty()) {
            throw new ValidationException("Documents do not exist");
        }

        for (DocumentInfoDto document : context.getDocuments()) {
            DocumentVerificationResult result = verificationClient.verify(document);

            if (!result.valid()) {
                throw new ValidationException(
                        "Document %s was rejected: %s".formatted(
                                document.documentId(),
                                result.reason()));
            }
        }
    }
}
