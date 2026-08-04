package com.ikano.ikanotest.factory;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;

public record PolicyKey(Country country, CustomerType customerType) {}
