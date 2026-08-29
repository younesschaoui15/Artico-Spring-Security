package com.chaoui.artico.validation.iban;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AppIBANValidator implements ConstraintValidator<AppIBAN, String> {
    @Override
    public void initialize(AppIBAN constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
