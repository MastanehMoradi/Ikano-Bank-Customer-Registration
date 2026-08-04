package com.ikano.ikanotest.domain;

import java.time.LocalDate;

public record IndividualInformation(
        String firstName,
        String lastName,
        LocalDate birthDate,
        String personalNumber,
        String email,
        String phoneNumber) {
}