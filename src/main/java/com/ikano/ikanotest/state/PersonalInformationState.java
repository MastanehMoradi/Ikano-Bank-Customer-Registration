package com.ikano.ikanotest.state;



import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.exception.InvalidRegistrationStateException;
import com.ikano.ikanotest.factory.RegistrationPolicyFactory;
import com.ikano.ikanotest.policy.RegistrationPolicy;
import com.ikano.ikanotest.domain.RegistrationContext;
import org.springframework.stereotype.Component;

@Component
public class PersonalInformationState
        implements RegistrationState {

    private final RegistrationPolicyFactory policyFactory;

    public PersonalInformationState(
            RegistrationPolicyFactory policyFactory) {
        this.policyFactory = policyFactory;
    }

    @Override
    public RegistrationStatus status() {
        return RegistrationStatus.PERSONAL_INFORMATION;
    }

    @Override
    public void handle(RegistrationContext context) {

        if (context.getCurrentState()
                != RegistrationStatus.PERSONAL_INFORMATION) {

            throw new InvalidRegistrationStateException(
                    "Expected PERSONAL_INFORMATION but was "
                            + context.getCurrentState());
        }

        RegistrationPolicy policy =
                policyFactory.getPolicy(
                        context.getCountryCode(),
                        context.getCustomerType());

        policy.validate(
                RegistrationStatus.PERSONAL_INFORMATION,
                context);
    }
}
