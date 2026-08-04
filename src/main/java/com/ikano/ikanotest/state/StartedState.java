package com.ikano.ikanotest.state;

import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.exception.InvalidRegistrationStateException;

public class StartedState implements RegistrationState{

    @Override
    public RegistrationStatus status() {
        return RegistrationStatus.STARTED;
    }

    @Override
    public void handle(RegistrationContext context) {
        if (context.getCurrentState()
                != RegistrationStatus.STARTED) {

            throw new InvalidRegistrationStateException(
                    "Expected PERSONAL_INFORMATION but was "
                            + context.getCurrentState());
        }
    }
}
