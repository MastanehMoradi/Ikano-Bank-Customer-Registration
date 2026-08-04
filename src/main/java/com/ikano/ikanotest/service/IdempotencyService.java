package com.ikano.ikanotest.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ikano.ikanotest.domain.model.entity.IdempotencyRecordEntity;
import com.ikano.ikanotest.domain.repository.IdempotencyRepository;
import com.ikano.ikanotest.exception.IdempotencyConflictException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final IdempotencyRepository repository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(
            IdempotencyRepository repository,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.objectMapper = objectMapper;
    }


    @Transactional
    public <T> T execute(
            String idempotencyKey,
            UUID registrationId,
            Object request,
            Class<T> responseType,
            Supplier<T> operation) {

        String requestHash = createRequestHash(
                registrationId,
                request);

        Optional<IdempotencyRecordEntity> existing =
                repository.findByKey(idempotencyKey);

        if (existing.isPresent()) {
            return handleExisting(
                    existing.get(),
                    requestHash,
                    responseType);
        }

        T response = operation.get();

        IdempotencyRecordEntity entity= new IdempotencyRecordEntity();
        entity.setKey(idempotencyKey);
        entity.setRequestHash(requestHash);
        entity.setResponse(serialize(response));
        entity.setCreatedAt(LocalDateTime.now());

        repository.save(entity);

        return response;
    }

    private <T> T handleExisting(
            IdempotencyRecordEntity record,
            String requestHash,
            Class<T> responseType) {

        if (!record.getRequestHash()
                .equals(requestHash)) {

            throw new IdempotencyConflictException(
                    "The idempotency key was already used "
                            + "for a different request");
        }

        return deserialize(record.getResponse(), responseType);
    }

    private String createRequestHash(
            UUID registrationId,
            Object request) {
        // Use canonical JSON plus SHA-256 in production.
        return registrationId + ":" + serialize(request);
    }

    private String serialize(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private <T> T deserialize(String json, Class<T> responseType) {
        try {
            return objectMapper.readValue(json, responseType);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
