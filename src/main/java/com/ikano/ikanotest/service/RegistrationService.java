package com.ikano.ikanotest.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ikano.ikanotest.api.dto.DocumentInfoDto;
import com.ikano.ikanotest.api.dto.RegisterRequestDto;
import com.ikano.ikanotest.api.dto.RegisterationResponseDto;
import com.ikano.ikanotest.api.dto.SwedenIndividualInfoRequestDto;
import com.ikano.ikanotest.domain.IndividualInformation;
import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationSessionEntity;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.domain.repository.RegistrationRepository;
import com.ikano.ikanotest.exception.RegistrationNotFoundException;
import com.ikano.ikanotest.factory.RegistrationStateFactory;
import com.ikano.ikanotest.factory.RegistrationPolicyFactory;
import com.ikano.ikanotest.mapper.RegisterationMapper;
import com.ikano.ikanotest.policy.RegistrationPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final RegisterationMapper mapper;
    private final RegistrationStateFactory stateFactory;
    private final RegistrationPolicyFactory policyFactory;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            RegisterationMapper mapper,
            RegistrationStateFactory stateFactory,
            RegistrationPolicyFactory policyFactory,
            IdempotencyService idempotencyService,
            ObjectMapper objectMapper) {
        this.registrationRepository = registrationRepository;
        this.mapper = mapper;
        this.stateFactory = stateFactory;
        this.policyFactory = policyFactory;
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }


    @Transactional(readOnly = true)
    public RegisterationResponseDto getRegisteration(UUID registrationId) {
        return mapper.toDto(findRegistration(registrationId));
    }

    public RegisterationResponseDto initiate(UUID registrationId, String idempotencyKey, RegisterRequestDto requestDto) {
        return idempotencyService.execute(
                idempotencyKey,
                registrationId,
                requestDto,
                RegisterationResponseDto.class,
                () -> initiateCustomer(registrationId, requestDto));
    }

    private RegisterationResponseDto initiateCustomer(UUID registrationId, RegisterRequestDto requestDto) {
        RegistrationSessionEntity entity = new RegistrationSessionEntity();
        entity.setId(registrationId);
        entity.setCountryCode(requestDto.country());
        entity.setCustomerType(requestDto.customerType());
        entity.setCurrentState(RegistrationStatus.STARTED);
        entity.setRegistrationData(serialize(requestDto));
        registrationRepository.save(entity);
        return new RegisterationResponseDto(
                registrationId,
                RegistrationStatus.STARTED,
                entity.getVersion());
    }

    public RegisterationResponseDto submitIndividualInformation(
            UUID registrationId,
            String idempotencyKey,
            SwedenIndividualInfoRequestDto request) {
        return idempotencyService.execute(
                idempotencyKey,
                registrationId,
                request,
                RegisterationResponseDto.class,
                () -> processIndividualInformation(registrationId, request));
    }

    private RegisterationResponseDto processIndividualInformation(
            UUID registrationId,
            SwedenIndividualInfoRequestDto request) {
        RegistrationSessionEntity registration = findRegistration(registrationId);
        RegistrationContext context = createContext(
                registration,
                RegistrationStatus.PERSONAL_INFORMATION);
        IndividualInformation information = toIndividualInformation(request);
        context.updateIndividualInformation(information);

        return validateAndPersist(registration, context, serialize(information));
    }

    public RegisterationResponseDto consentOfTax(
            UUID registrationId,
            String idempotencyKey,
            SwedenIndividualInfoRequestDto request) {
        return idempotencyService.execute(
                idempotencyKey,
                registrationId,
                request,
                RegisterationResponseDto.class,
                () -> processTaxConsent(registrationId, request));
    }

    private RegisterationResponseDto processTaxConsent(
            UUID registrationId,
            SwedenIndividualInfoRequestDto request) {
        RegistrationSessionEntity registration = findRegistration(registrationId);
        RegistrationContext context = createContext(registration, RegistrationStatus.CONSENT_TAX);
        IndividualInformation information = toIndividualInformation(request);
        context.updateIndividualInformation(information);

        return validateAndPersist(registration, context, serialize(information));
    }

    public RegisterationResponseDto collectDocuments(
            UUID registrationId,
            String idempotencyKey,
            List<DocumentInfoDto> documents) {
        return idempotencyService.execute(
                idempotencyKey,
                registrationId,
                documents,
                RegisterationResponseDto.class,
                () -> processDocuments(registrationId, documents));
    }

    private RegisterationResponseDto processDocuments(
            UUID registrationId,
            List<DocumentInfoDto> documents) {
        RegistrationSessionEntity registration = findRegistration(registrationId);
        RegistrationContext context = createContext(registration, RegistrationStatus.DOCUMENTS);
        context.updateIndividualInformation(
                deserialize(registration.getRegistrationData(), IndividualInformation.class));
        context.replaceDocuments(documents);

        return validateAndPersist(registration, context, serialize(documents));
    }

    public RegisterationResponseDto complete(UUID registrationId, String idempotencyKey) {
        return idempotencyService.execute(
                idempotencyKey,
                registrationId,
                "complete",
                RegisterationResponseDto.class,
                () -> completeRegistration(registrationId));
    }

    private RegisterationResponseDto completeRegistration(UUID registrationId) {
        RegistrationSessionEntity registration = findRegistration(registrationId);
        String registrationData = registration.getRegistrationData();

        if (registration.getCurrentState() == RegistrationStatus.DOCUMENTS) {
            RegistrationContext creditContext = createContext(registration, RegistrationStatus.CREDIT);
            validateAndPersist(registration, creditContext, registrationData);
        }

        RegistrationContext completedContext = createContext(registration, RegistrationStatus.COMPLETED);
        return validateAndPersist(registration, completedContext, registrationData);
    }

    private RegistrationSessionEntity findRegistration(UUID registrationId) {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(
                        registrationId + " not found"));
    }

    private RegistrationContext createContext(
            RegistrationSessionEntity registration,
            RegistrationStatus state) {
        RegistrationPolicy policy = policyFactory.getPolicy(
                registration.getCountryCode(),
                registration.getCustomerType());
        policy.validateTransition(registration.getCurrentState(), state);

        return new RegistrationContext(
                registration.getId(),
                registration.getCountryCode(),
                registration.getCustomerType(),
                state);
    }

    private RegisterationResponseDto validateAndPersist(
            RegistrationSessionEntity registration,
            RegistrationContext context,
            String registrationData) {
        stateFactory.getState(context.getCurrentState()).handle(context);

        registration.setCurrentState(context.getCurrentState());
        registration.setRegistrationData(registrationData);
        registrationRepository.save(registration);

        return toResponse(context);
    }

    private RegisterationResponseDto toResponse(RegistrationContext context) {
        return new RegisterationResponseDto(
                context.getRegistrationId(),
                context.getCurrentState(),
                context.getVersion());
    }

    private String serialize(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize registration data", e);
        }
    }

    private <T> T deserialize(String value, Class<T> type) {
        try {
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not deserialize registration data", e);
        }
    }

    private IndividualInformation toIndividualInformation(SwedenIndividualInfoRequestDto request) {
        return new IndividualInformation(
                request.firstName(),
                request.lastName(),
                request.birthDate(),
                request.personalNumber(),
                request.email(),
                request.phoneNumber());
    }
}
