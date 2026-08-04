package com.ikano.ikanotest.api;


import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.domain.repository.IdempotencyRepository;
import com.ikano.ikanotest.domain.repository.RegistrationRepository;
import com.ikano.ikanotest.exception.DocumentVerificationUnavailableException;
import com.ikano.ikanotest.integration.DocumentVerificationClient;
import com.ikano.ikanotest.integration.DocumentVerificationResult;
import com.ikano.ikanotest.client.PepSanctionsClient;
import com.ikano.ikanotest.client.PepSanctionsVerificationResult;
import com.ikano.ikanotest.exception.PepSanctionsServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("unit-tests")
class RegistrationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @MockitoBean
    private DocumentVerificationClient documentVerificationClient;

    @MockitoBean
    private PepSanctionsClient pepSanctionsClient;

    @BeforeEach
    void cleanDatabase() {
        idempotencyRepository.deleteAll();
        registrationRepository.deleteAll();
        when(documentVerificationClient.verify(any()))
                .thenReturn(new DocumentVerificationResult(true, "Verified"));
        when(pepSanctionsClient.verify(any()))
                .thenReturn(new PepSanctionsVerificationResult(true, "Clear"));
    }

    @Test
    void initiateAndGetRegistrationThroughHttpServiceAndRepository() throws Exception {
        UUID registrationId = UUID.randomUUID();

        initiate(registrationId, "initiate-key");

        mockMvc.perform(get("/api/registrations/{id}", registrationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                .andExpect(jsonPath("$.currentState").value("STARTED"));

        var stored = registrationRepository.findById(registrationId).orElseThrow();
        assertThat(stored.getCountryCode().name()).isEqualTo("SWEDEN");
        assertThat(stored.getCustomerType().name()).isEqualTo("INDIVIDUAL");
        assertThat(stored.getCurrentState()).isEqualTo(RegistrationStatus.STARTED);
    }

    @Test
    void openApiDescriptionIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("Customer Registration API"))
                .andExpect(jsonPath("$.paths['/api/registrations/{registrationId}/documents']").exists())
                .andExpect(jsonPath("$.paths['/api/registrations/{registrationId}/complete']").exists());
    }

    @Test
    void swaggerUiIsAvailableInBrowser() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void stateChangingRequestWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/registrations/{id}/initiate", UUID.randomUUID())
                        .header("Idempotency-Key", "missing-csrf-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"country\":\"SWEDEN\",\"customerType\":\"INDIVIDUAL\"}"))
                .andExpect(status().isForbidden());

        assertThat(registrationRepository.count()).isZero();
        assertThat(idempotencyRepository.count()).isZero();
    }

    @Test
    void submitIndividualInformationThroughPolicyRulesAndPersistence() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "individual-initiate-key");

        submitIndividualInformation(registrationId, "individual-information-key");

        var stored = registrationRepository.findById(registrationId).orElseThrow();
        assertThat(stored.getCurrentState()).isEqualTo(RegistrationStatus.PERSONAL_INFORMATION);
        assertThat(stored.getRegistrationData()).contains("19900101-1234");
        assertThat(idempotencyRepository.count()).isEqualTo(2);
    }

    @Test
    void repeatedRequestWithSameIdempotencyKeyReturnsStoredTypedResponse() throws Exception {
        UUID registrationId = UUID.randomUUID();
        String request = "{\"country\":\"SWEDEN\",\"customerType\":\"INDIVIDUAL\"}";

        for (int requestNumber = 0; requestNumber < 2; requestNumber++) {
            mockMvc.perform(post("/api/registrations/{id}/initiate", registrationId)
                            .with(csrf())
                            .header("Idempotency-Key", "replayed-key")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                    .andExpect(jsonPath("$.currentState").value("STARTED"));
        }

        assertThat(registrationRepository.count()).isEqualTo(1);
        assertThat(idempotencyRepository.count()).isEqualTo(1);
    }

    @Test
    void consentTaxContinuesThroughStatePolicyAndRepository() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "consent-initiate-key");
        submitIndividualInformation(registrationId, "consent-individual-key");
        submitConsentTax(registrationId, "consent-tax-key", "19900101-1234");

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.CONSENT_TAX);
        assertThat(idempotencyRepository.count()).isEqualTo(3);
    }

    @Test
    void collectDocumentsContinuesThroughStatePolicyAndRepository() throws Exception {
        UUID registrationId = registrationAtConsentTax("documents");

        submitDocuments(registrationId, "documents-submit-key");

        var stored = registrationRepository.findById(registrationId).orElseThrow();
        assertThat(stored.getCurrentState()).isEqualTo(RegistrationStatus.DOCUMENTS);
        assertThat(stored.getRegistrationData()).contains("TAX_CERTIFICATE");
        assertThat(idempotencyRepository.count()).isEqualTo(4);
    }

    @Test
    void rejectedExternalDocumentDoesNotAdvanceRegistration() throws Exception {
        UUID registrationId = registrationAtConsentTax("rejected-document");
        when(documentVerificationClient.verify(any()))
                .thenReturn(new DocumentVerificationResult(false, "Document is unreadable"));

        mockMvc.perform(put("/api/registrations/{id}/documents", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "rejected-document-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(documentsRequest()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("Document is unreadable")));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.CONSENT_TAX);
        assertThat(idempotencyRepository.count()).isEqualTo(3);
    }

    @Test
    void unavailableDocumentServiceReturnsServiceUnavailable() throws Exception {
        UUID registrationId = registrationAtConsentTax("unavailable-document-service");
        when(documentVerificationClient.verify(any()))
                .thenThrow(new DocumentVerificationUnavailableException(
                        "Document verification service is unavailable"));

        mockMvc.perform(put("/api/registrations/{id}/documents", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "unavailable-document-service-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(documentsRequest()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "Document verification service is unavailable"));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.CONSENT_TAX);
        assertThat(idempotencyRepository.count()).isEqualTo(3);
    }

    @Test
    void completeFinishesTheEntireRegistrationWorkflow() throws Exception {
        UUID registrationId = registrationAtConsentTax("complete");
        submitDocuments(registrationId, "complete-documents-key");

        mockMvc.perform(put("/api/registrations/{id}/complete", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "complete-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                .andExpect(jsonPath("$.currentState").value("COMPLETED"));

        mockMvc.perform(get("/api/registrations/{id}", registrationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentState").value("COMPLETED"));
        assertThat(idempotencyRepository.count()).isEqualTo(5);
    }

    @Test
    void invalidConsentInformationIsRejectedWithoutAdvancingState() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "invalid-consent-initiate-key");
        submitIndividualInformation(registrationId, "invalid-consent-individual-key");

        mockMvc.perform(put("/api/registrations/{id}/consent-tax", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "invalid-consent-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(individualInformationRequest("invalid-number")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid personal number."));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.PERSONAL_INFORMATION);
        assertThat(idempotencyRepository.count()).isEqualTo(2);
    }

    @Test
    void pepOrSanctionsMatchRejectsConsentWithoutAdvancingState() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "pep-match-initiate-key");
        submitIndividualInformation(registrationId, "pep-match-individual-key");
        when(pepSanctionsClient.verify(any()))
                .thenReturn(new PepSanctionsVerificationResult(
                        false,
                        "Potential sanctions-list match"));

        mockMvc.perform(put("/api/registrations/{id}/consent-tax", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "pep-match-consent-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(individualInformationRequest("19900101-1234")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "PEP/sanctions screening rejected the customer: "
                                + "Potential sanctions-list match"));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.PERSONAL_INFORMATION);
        assertThat(idempotencyRepository.count()).isEqualTo(2);
    }

    @Test
    void unavailablePepSanctionsServiceReturnsServiceUnavailable() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "pep-unavailable-initiate-key");
        submitIndividualInformation(registrationId, "pep-unavailable-individual-key");
        when(pepSanctionsClient.verify(any()))
                .thenThrow(new PepSanctionsServiceUnavailableException(
                        "PEP/sanctions service is unavailable"));

        mockMvc.perform(put("/api/registrations/{id}/consent-tax", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "pep-unavailable-consent-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(individualInformationRequest("19900101-1234")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "PEP/sanctions service is unavailable"));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.PERSONAL_INFORMATION);
        assertThat(idempotencyRepository.count()).isEqualTo(2);
    }

    @Test
    void emptyDocumentsAreRejectedWithoutAdvancingState() throws Exception {
        UUID registrationId = registrationAtConsentTax("empty-documents");

        mockMvc.perform(put("/api/registrations/{id}/documents", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "empty-documents-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Documents do not exist"));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.CONSENT_TAX);
        assertThat(idempotencyRepository.count()).isEqualTo(3);
    }

    @Test
    void documentsCannotRunBeforePersistedRegistrationReachesConsentTax() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "out-of-order-initiate-key");

        String documents = """
                [{
                  "documentId": "%s",
                  "documentType": "TAX_CERTIFICATE",
                  "storageReference": "registrations/tax-certificate.pdf",
                  "uploadedAt": "2026-08-03T10:15:30Z"
                }]
                """.formatted(UUID.randomUUID());

        mockMvc.perform(put("/api/registrations/{id}/documents", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "out-of-order-documents-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(documents))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Cannot move from STARTED to DOCUMENTS"));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCurrentState())
                .isEqualTo(RegistrationStatus.STARTED);
        assertThat(idempotencyRepository.count()).isEqualTo(1);
    }

    @Test
    void completeUnknownRegistrationReturnsNotFound() throws Exception {
        mockMvc.perform(put("/api/registrations/{id}/complete", UUID.randomUUID())
                        .with(csrf())
                        .header("Idempotency-Key", "unknown-complete-key"))
                .andExpect(status().isNotFound());

        assertThat(idempotencyRepository.count()).isZero();
    }

    @Test
    void reusingIdempotencyKeyForDifferentRequestReturnsConflict() throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, "conflicting-key");

        mockMvc.perform(post("/api/registrations/{id}/initiate", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", "conflicting-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"country\":\"SPAIN\",\"customerType\":\"INDIVIDUAL\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "The idempotency key was already used for a different request"));

        assertThat(registrationRepository.findById(registrationId).orElseThrow().getCountryCode().name())
                .isEqualTo("SWEDEN");
        assertThat(idempotencyRepository.count()).isEqualTo(1);
    }

    @Test
    void missingPersonalNumberIsRejectedBySwedishPersonalNumberRule() throws Exception {
        assertIndividualInformationRejected(
                "",
                "Swedish personal number is required",
                "missing-personal-number");
    }

    @Test
    void malformedPersonalNumberIsRejectedBySwedishPersonalNumberRule() throws Exception {
        assertIndividualInformationRejected(
                "not-a-personal-number",
                "Swedish personal number has an invalid format",
                "malformed-personal-number");
    }

    @Test
    void personalNumberStartingWithZeroIsRejectedByBankRule() throws Exception {
        assertIndividualInformationRejected(
                "09900101-1234",
                "Personal Number is wrong",
                "bank-rejected-personal-number");
    }

    @Test
    void personalNumberEndingWithZeroIsRejectedByAddressRule() throws Exception {
        assertIndividualInformationRejected(
                "19900101-1230",
                "Invalid personal number.",
                "address-rejected-personal-number");
    }

    private void initiate(UUID registrationId, String idempotencyKey) throws Exception {
        mockMvc.perform(post("/api/registrations/{id}/initiate", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"country\":\"SWEDEN\",\"customerType\":\"INDIVIDUAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                .andExpect(jsonPath("$.currentState").value("STARTED"));
    }

    private void submitIndividualInformation(UUID registrationId, String idempotencyKey) throws Exception {
        mockMvc.perform(put("/api/registrations/{id}/individual-information", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(individualInformationRequest("19900101-1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                .andExpect(jsonPath("$.currentState").value("PERSONAL_INFORMATION"));
    }

    private void submitConsentTax(
            UUID registrationId,
            String idempotencyKey,
            String personalNumber) throws Exception {
        mockMvc.perform(put("/api/registrations/{id}/consent-tax", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(individualInformationRequest(personalNumber)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                .andExpect(jsonPath("$.currentState").value("CONSENT_TAX"));
    }

    private void submitDocuments(UUID registrationId, String idempotencyKey) throws Exception {
        mockMvc.perform(put("/api/registrations/{id}/documents", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(documentsRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationId").value(registrationId.toString()))
                .andExpect(jsonPath("$.currentState").value("DOCUMENTS"));
    }

    private String documentsRequest() {
        return """
                [{
                  "documentId": "%s",
                  "documentType": "TAX_CERTIFICATE",
                  "storageReference": "registrations/tax-certificate.pdf",
                  "uploadedAt": "2026-08-03T10:15:30Z"
                }]
                """.formatted(UUID.randomUUID());
    }

    private UUID registrationAtConsentTax(String keyPrefix) throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, keyPrefix + "-initiate-key");
        submitIndividualInformation(registrationId, keyPrefix + "-individual-key");
        submitConsentTax(registrationId, keyPrefix + "-consent-key", "19900101-1234");
        return registrationId;
    }

    private String individualInformationRequest(String personalNumber) {
        return """
                {
                  "firstName": "Ada",
                  "lastName": "Lovelace",
                  "birthDate": "1990-01-01",
                  "personalNumber": "%s",
                  "email": "ada@example.com",
                  "phoneNumber": "+46701234567",
                  "address": "Stockholm"
                }
                """.formatted(personalNumber);
    }

    private void assertIndividualInformationRejected(
            String personalNumber,
            String expectedMessage,
            String keyPrefix) throws Exception {
        UUID registrationId = UUID.randomUUID();
        initiate(registrationId, keyPrefix + "-initiate");

        mockMvc.perform(put("/api/registrations/{id}/individual-information", registrationId)
                        .with(csrf())
                        .header("Idempotency-Key", keyPrefix + "-submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(individualInformationRequest(personalNumber)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(expectedMessage));

        var stored = registrationRepository.findById(registrationId).orElseThrow();
        assertThat(stored.getCurrentState()).isEqualTo(RegistrationStatus.STARTED);
        assertThat(idempotencyRepository.count()).isEqualTo(1);
    }
}
