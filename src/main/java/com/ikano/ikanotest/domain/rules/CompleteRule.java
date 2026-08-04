package com.ikano.ikanotest.domain.rules;

import com.ikano.ikanotest.domain.RegistrationContext;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class CompleteRule implements ValidationRule{
    @Override
    public void validate(RegistrationContext context) {
        // develop some validations if we need to check every info is correct to finalize
        if(context.getRegistrationId() == null){
            throw new ValidationException("No registration");
        }
    }
}
