package com.ikano.ikanotest.domain;

public record BusinessInformation(
        String legalName,
        String organizationNumber,
        String vatNumber,
        String email,
        String phoneNumber) {
}