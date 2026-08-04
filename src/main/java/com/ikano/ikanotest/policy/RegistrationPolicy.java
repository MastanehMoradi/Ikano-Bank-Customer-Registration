package com.ikano.ikanotest.policy;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;
import com.ikano.ikanotest.domain.RegistrationContext;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.domain.rules.ValidationRule;
import com.ikano.ikanotest.exception.InvalidRegistrationStateException;

import java.util.List;
import java.util.Map;

public interface RegistrationPolicy {

    Country countryCode();

    CustomerType customerType();


    List<RegistrationStatus> workflow();

    Map<RegistrationStatus, List<ValidationRule>> rules();

    default void validate(
            RegistrationStatus status,
            RegistrationContext context) {

        rules().getOrDefault(status, List.of())
                .forEach(rule -> rule.validate(context));
    }

    default void validateTransition(
            RegistrationStatus current,
            RegistrationStatus requested) {

        List<RegistrationStatus> workflow = workflow();
        int currentIndex = workflow.indexOf(current);

        if (currentIndex < 0 ||
                currentIndex + 1 >= workflow.size() ||
                workflow.get(currentIndex + 1) != requested) {

            throw new InvalidRegistrationStateException(
                    "Cannot move from " + current + " to " + requested);
        }
    }

    default RegistrationStatus nextAfter(RegistrationStatus current) {
        List<RegistrationStatus> workflow = workflow();
        int currentIndex = workflow.indexOf(current);

        if (currentIndex < 0 || currentIndex + 1 >= workflow.size()) {
            throw new InvalidRegistrationStateException(
                    "No state follows " + current);
        }

        return workflow.get(currentIndex + 1);
    }
}

