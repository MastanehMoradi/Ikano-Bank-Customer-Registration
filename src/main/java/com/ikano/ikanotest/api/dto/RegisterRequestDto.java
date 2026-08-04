package com.ikano.ikanotest.api.dto;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;

public record RegisterRequestDto(Country country, CustomerType customerType) {
}
