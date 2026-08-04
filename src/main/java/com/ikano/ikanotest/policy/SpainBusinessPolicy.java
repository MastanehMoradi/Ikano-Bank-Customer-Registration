package com.ikano.ikanotest.policy;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.domain.rules.ValidationRule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class SpainBusinessPolicy implements RegistrationPolicy {

    /*
    Based on the status of a registration define the required rules for that step for Business customers from Spain
    the similar code has been developed in SwedenIndividualPolicy class as a reference
  */


    @Override
    public Country countryCode() {
        return Country.SPAIN;
    }

    @Override
    public CustomerType customerType() {
        return CustomerType.BUSINESS;
    }

    @Override
    public List<RegistrationStatus> workflow() {
        return List.of(
                RegistrationStatus.STARTED,
                RegistrationStatus.BUSINESS_INFORMATION,
                RegistrationStatus.DOCUMENTS,
                RegistrationStatus.CONSENT_TAX,
                RegistrationStatus.COMPLETED);
    }

    @Override
    public Map<RegistrationStatus, List<ValidationRule>> rules() {
        return Map.of();
    }
}
