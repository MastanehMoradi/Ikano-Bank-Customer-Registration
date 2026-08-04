package com.ikano.ikanotest.client;

import com.ikano.ikanotest.api.dto.DocumentInfoDto;
import com.ikano.ikanotest.domain.enums.DocumentType;
import com.ikano.ikanotest.exception.DocumentVerificationUnavailableException;
import com.ikano.ikanotest.integration.DocumentVerificationClient;
import com.ikano.ikanotest.integration.DocumentVerificationResult;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class HttpDocumentVerificationClient implements DocumentVerificationClient {

    private final RestClient restClient;

    public HttpDocumentVerificationClient(
            @Qualifier("documentVerificationRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public DocumentVerificationResult verify(DocumentInfoDto document) {
        try {
            DocumentVerificationResult result = restClient.post()
                    .uri("/api/documents/verify")
                    .body(new VerificationRequest(
                            document.documentId(),
                            document.documentType(),
                            document.storageReference()))
                    .retrieve()
                    .body(DocumentVerificationResult.class);

            if (result == null) {
                throw new DocumentVerificationUnavailableException(
                        "Document verification service returned an empty response");
            }

            return result;
        } catch (RestClientException exception) {
            throw new DocumentVerificationUnavailableException(
                    "Document verification service is unavailable",
                    exception);
        }
    }

    private record VerificationRequest(
            UUID documentId,
            DocumentType documentType,
            String storageReference) {
    }
}
