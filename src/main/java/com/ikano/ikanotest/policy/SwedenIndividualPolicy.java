package com.ikano.ikanotest.policy;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationStatus;
import com.ikano.ikanotest.domain.rules.AddressRule;
import com.ikano.ikanotest.domain.rules.BankRule;
import com.ikano.ikanotest.domain.rules.CompleteRule;
import com.ikano.ikanotest.domain.rules.ConsentRule;
import com.ikano.ikanotest.domain.rules.DocumentRule;
import com.ikano.ikanotest.domain.rules.SwedishPersonalCreditRule;
import com.ikano.ikanotest.domain.rules.SwedishPersonalNumberRule;
import com.ikano.ikanotest.domain.rules.TaxNumberRule;
import com.ikano.ikanotest.domain.rules.ValidationRule;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class SwedenIndividualPolicy implements RegistrationPolicy {

    private final Map<RegistrationStatus, List<ValidationRule>> rules;

    public SwedenIndividualPolicy(
            SwedishPersonalNumberRule personalNumberRule,
            BankRule bankRule,
            AddressRule addressRule,
            ConsentRule consentRule,
            TaxNumberRule taxNumberRule,
            DocumentRule documentRule,
            SwedishPersonalCreditRule swedishPersonalCreditRule,
            CompleteRule completeRule) {

        rules = new EnumMap<>(RegistrationStatus.class);
        rules.put(
                RegistrationStatus.PERSONAL_INFORMATION,
                List.of(personalNumberRule, bankRule, addressRule));
        rules.put(
                RegistrationStatus.CONSENT_TAX,
                List.of(consentRule, taxNumberRule));
        rules.put(
                RegistrationStatus.DOCUMENTS,
                List.of(documentRule));
        rules.put(
                RegistrationStatus.CREDIT,
                List.of(swedishPersonalCreditRule));
        rules.put(
                RegistrationStatus.COMPLETED,
                List.of(completeRule));
    }

    @Override
    public Country countryCode() {
        return Country.SWEDEN;
    }

    @Override
    public CustomerType customerType() {
        return CustomerType.INDIVIDUAL;
    }

    @Override
    public List<RegistrationStatus> workflow() {
        return List.of(
                RegistrationStatus.STARTED,
                RegistrationStatus.PERSONAL_INFORMATION,
                RegistrationStatus.CONSENT_TAX,
                RegistrationStatus.DOCUMENTS,
                RegistrationStatus.CREDIT,
                RegistrationStatus.COMPLETED);
    }

    @Override
    public Map<RegistrationStatus, List<ValidationRule>> rules() {
        return rules;
    }
}
