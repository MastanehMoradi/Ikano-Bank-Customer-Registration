package com.ikano.ikanotest.api.dto;

import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;

import java.util.UUID;

public record RegisterationResponseDto(
        UUID registrationId,
        RegistrationStatus currentState,
        long version
) {
}
