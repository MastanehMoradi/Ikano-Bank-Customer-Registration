package com.ikano.ikanotest.domain;


import com.ikano.ikanotest.api.dto.DocumentInfoDto;
import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RegistrationContext {

    @Getter
    private UUID registrationId;

    @Getter
    private Country countryCode;

    @Getter
    private CustomerType customerType;

    @Getter
    private RegistrationStatus currentState;

    @Getter
    private IndividualInformation individualInformation;

    @Getter
    private BusinessInformation businessInformation;

    @Getter
    private AddressInformation addressInformation;

    private List<DocumentInfoDto> documents = new ArrayList<>();

    @Getter
    private Instant createdAt;

    @Getter
    private Instant updatedAt;

    @Getter
    private long version;

    private RegistrationContext() {
        // Required by persistence frameworks
    }

    public RegistrationContext(
            UUID registrationId,
            Country countryCode,
            CustomerType customerType,
            RegistrationStatus status) {

        if (registrationId == null) {
            throw new IllegalArgumentException(
                    "Registration ID is required");
        }

        if (countryCode == null ) {
            throw new IllegalArgumentException(
                    "Country code is required");
        }

        if (customerType == null) {
            throw new IllegalArgumentException(
                    "Customer type is required");
        }

        this.registrationId = registrationId;
        this.countryCode = countryCode;
        this.customerType = customerType;
        this.currentState = status;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void updateIndividualInformation(
            IndividualInformation information) {

        requireCustomerType(CustomerType.INDIVIDUAL);

        if (information == null) {
            throw new IllegalArgumentException(
                    "Individual information is required");
        }

        this.individualInformation = information;
        markUpdated();
    }

    public void updateBusinessInformation(
            BusinessInformation information) {

        requireCustomerType(CustomerType.BUSINESS);

        if (information == null) {
            throw new IllegalArgumentException(
                    "Business information is required");
        }

        this.businessInformation = information;
        markUpdated();
    }

    public void updateAddress(AddressInformation address) {
        if (address == null) {
            throw new IllegalArgumentException(
                    "Address information is required");
        }

        this.addressInformation = address;
        markUpdated();
    }

    public void replaceDocuments(List<DocumentInfoDto> documents) {
        if (documents == null) {
            throw new IllegalArgumentException(
                    "Documents cannot be null");
        }

        this.documents = new ArrayList<>(documents);
        markUpdated();
    }

    public void addDocument(DocumentInfoDto document) {
        if (document == null) {
            throw new IllegalArgumentException(
                    "Document is required");
        }

        this.documents.add(document);
        markUpdated();
    }

    public void moveTo(RegistrationStatus nextState) {
        if (nextState == null) {
            throw new IllegalArgumentException(
                    "Next registration state is required");
        }

        this.currentState = nextState;
        markUpdated();
    }

    public boolean isIndividual() {
        return customerType == CustomerType.INDIVIDUAL;
    }

    public boolean isBusiness() {
        return customerType == CustomerType.BUSINESS;
    }

    private void requireCustomerType(CustomerType expectedType) {
        if (customerType != expectedType) {
            throw new IllegalStateException(
                    "Operation is only valid for customer type "
                            + expectedType);
        }
    }

    private void markUpdated() {
        this.updatedAt = Instant.now();
    }

    public List<DocumentInfoDto> getDocuments() {
        return List.copyOf(documents);
    }

}