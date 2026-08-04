package com.ikano.ikanotest.domain.rules;


import com.ikano.ikanotest.domain.RegistrationContext;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Component;

import java.net.http.HttpClient;

@Component
public class BankRule implements ValidationRule{

    //define configs for this api call in Beans
//    private final HttpClient bankClient;

//    public BankRule(HttpClient bankClient) {
//        this.bankClient = bankClient;
//    }

    @Override
    public void validate(RegistrationContext context) {

        //call bank apis to validate and return results with bankClient

        if (context.getIndividualInformation()== null ||
                context.getIndividualInformation().personalNumber()== null ||
            context.getIndividualInformation().personalNumber().startsWith("0")){
            throw new ValidationException(
                    "Personal Number is wrong");
        }

    }
}
