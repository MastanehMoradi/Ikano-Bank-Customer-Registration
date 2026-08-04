package com.ikano.ikanotest.client;

import com.ikano.ikanotest.domain.IndividualInformation;
import com.ikano.ikanotest.exception.PepSanctionsServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;

@Component
public class HttpPepSanctionsClient implements PepSanctionsClient {

    private final RestClient restClient;

    public HttpPepSanctionsClient(
            @Qualifier("pepSanctionsRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public PepSanctionsVerificationResult verify(IndividualInformation information) {
        try {
            PepSanctionsVerificationResult result = restClient.post()
                    .uri("/api/pep-sanctions/verify")
                    .body(new PepSanctionsRequest(
                            information.firstName(),
                            information.lastName(),
                            information.birthDate(),
                            information.personalNumber()))
                    .retrieve()
                    .body(PepSanctionsVerificationResult.class);

            if (result == null) {
                throw new PepSanctionsServiceUnavailableException(
                        "PEP/sanctions service returned an empty response");
            }

            return result;
        } catch (RestClientException exception) {
            throw new PepSanctionsServiceUnavailableException(
                    "PEP/sanctions service is unavailable",
                    exception);
        }
    }

    private record PepSanctionsRequest(
            String firstName,
            String lastName,
            LocalDate birthDate,
            String personalNumber) {
    }
}
