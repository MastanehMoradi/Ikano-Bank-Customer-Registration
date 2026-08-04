package com.ikano.ikanotest.state;

import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.exception.InvalidRegistrationStateException;
import com.ikano.ikanotest.factory.RegistrationPolicyFactory;
import org.springframework.stereotype.Component;

@Component
public class ConsentState implements RegistrationState {

    private final RegistrationPolicyFactory policyFactory;

    public ConsentState(RegistrationPolicyFactory policyFactory) {
        this.policyFactory = policyFactory;
    }

    @Override
    public RegistrationStatus status() {
        return RegistrationStatus.CONSENT_TAX;
    }

    @Override
    public void handle(RegistrationContext context) {
        if (context.getCurrentState() != RegistrationStatus.CONSENT_TAX) {
            throw new InvalidRegistrationStateException(
                    "Expected CONSENT_TAX but was " + context.getCurrentState());
        }

        policyFactory.getPolicy(context.getCountryCode(), context.getCustomerType())
                .validate(RegistrationStatus.CONSENT_TAX, context);
    }
}
