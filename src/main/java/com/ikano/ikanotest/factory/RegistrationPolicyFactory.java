package com.ikano.ikanotest.factory;

import com.ikano.ikanotest.domain.enums.Country;
import com.ikano.ikanotest.domain.enums.CustomerType;
import com.ikano.ikanotest.policy.*;
import org.springframework.stereotype.Component;


import java.util.Map;

@Component
public class RegistrationPolicyFactory {

    private final Map<PolicyKey, RegistrationPolicy> policies;

    public RegistrationPolicyFactory(
            SwedenIndividualPolicy swedishIndividual,
            SwedenBusinessPolicy swedishBusiness,
            SpainBusinessPolicy spainBusinessPolicy,
            SpainIndividualPolicy spainIndividualPolicy) {

        policies = Map.of(
                new PolicyKey(Country.SWEDEN, CustomerType.INDIVIDUAL),
                swedishIndividual,

                new PolicyKey(Country.SWEDEN, CustomerType.BUSINESS),
                swedishBusiness,

                new PolicyKey(Country.SPAIN, CustomerType.INDIVIDUAL),
                spainIndividualPolicy,

                new PolicyKey(Country.SPAIN, CustomerType.BUSINESS),
                spainBusinessPolicy
                //other countries and customer types  ....
        );
    }
        public RegistrationPolicy getPolicy(
                Country country,
                CustomerType customerType) {

            RegistrationPolicy policy =
                    policies.get(new PolicyKey(country, customerType));

            if (policy == null) {
                throw new UnsupportedOperationException(
                        "No registration policy found.");
            }

            return policy;
        }

}