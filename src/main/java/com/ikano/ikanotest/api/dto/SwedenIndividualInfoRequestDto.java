package com.ikano.ikanotest.api.dto;

import java.time.LocalDate;

public record SwedenIndividualInfoRequestDto(
        String firstName,
        String lastName,
        LocalDate birthDate,
        String personalNumber,
        String email,
        String phoneNumber,
        String address
) {
}