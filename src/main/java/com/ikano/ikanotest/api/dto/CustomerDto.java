package com.ikano.ikanotest.api.dto;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;

public class CustomerDto {

    private Long id;
    private CustomerType customerType;
    private Country country;
    private String status;
}
