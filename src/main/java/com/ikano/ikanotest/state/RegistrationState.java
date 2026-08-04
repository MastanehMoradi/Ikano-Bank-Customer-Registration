package com.ikano.ikanotest.state;

import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;

public interface RegistrationState {
    RegistrationStatus status();
    void handle(RegistrationContext context);
}
