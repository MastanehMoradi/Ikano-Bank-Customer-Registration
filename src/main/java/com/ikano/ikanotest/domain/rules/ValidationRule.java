package com.ikano.ikanotest.domain.rules;

import com.ikano.ikanotest.domain.RegistrationContext;

public interface ValidationRule {

    void validate(RegistrationContext context);

}