package com.ikano.ikanotest.state;

import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.factory.RegistrationPolicyFactory;
import org.springframework.stereotype.Component;

@Component
public class CreditState implements RegistrationState {

    private final RegistrationPolicyFactory policyFactory;

    public CreditState(RegistrationPolicyFactory policyFactory) {
        this.policyFactory = policyFactory;
    }

    @Override
    public RegistrationStatus status() {
        return RegistrationStatus.CREDIT;
    }

    @Override
    public void handle(RegistrationContext context) {
        policyFactory.getPolicy(context.getCountryCode(), context.getCustomerType())
                .validate(RegistrationStatus.CREDIT, context);
    }
}
