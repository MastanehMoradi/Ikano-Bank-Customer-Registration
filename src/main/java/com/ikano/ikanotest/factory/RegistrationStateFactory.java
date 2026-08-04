package com.ikano.ikanotest.factory;

import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.state.RegistrationState;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
@Component
public class RegistrationStateFactory {

    private final Map<RegistrationStatus, RegistrationState> states;

    public RegistrationStateFactory(
            List<RegistrationState> registrationStates) {

        this.states = registrationStates.stream()
                .collect(Collectors.toUnmodifiableMap(
                        RegistrationState::status,
                        Function.identity()
                ));
    }

    public RegistrationState getState(
            RegistrationStatus status) {

        RegistrationState state = states.get(status);

        if (state == null) {
            throw new IllegalStateException(
                    "No registration state configured for " + status);
        }

        return state;
    }
}