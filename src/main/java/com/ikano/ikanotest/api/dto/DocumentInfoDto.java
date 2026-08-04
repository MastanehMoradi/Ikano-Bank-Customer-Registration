package com.ikano.ikanotest.api.dto;

import com.ikano.ikanotest.domain.enums.DocumentType;

import java.time.Instant;
import java.util.UUID;

public record DocumentInfoDto(
        UUID documentId,
        DocumentType documentType,
        String storageReference,
        Instant uploadedAt) {
}
