package com.ikano.ikanotest.domain;

public record AddressInformation(
        String street,
        String city,
        String postalCode,
        String countryCode) {
}