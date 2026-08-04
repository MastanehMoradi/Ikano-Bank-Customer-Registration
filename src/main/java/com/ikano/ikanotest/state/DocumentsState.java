package com.ikano.ikanotest.state;

import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.factory.RegistrationPolicyFactory;
import org.springframework.stereotype.Component;

@Component
public class DocumentsState implements RegistrationState{

    private final RegistrationPolicyFactory policyFactory;

    public DocumentsState(RegistrationPolicyFactory policyFactory) {
        this.policyFactory = policyFactory;
    }

    @Override
    public RegistrationStatus status() {
        return RegistrationStatus.DOCUMENTS;
    }

    @Override
    public void handle(RegistrationContext context) {
        policyFactory.getPolicy(context.getCountryCode(), context.getCustomerType())
                .validate(RegistrationStatus.DOCUMENTS, context);
    }
}
