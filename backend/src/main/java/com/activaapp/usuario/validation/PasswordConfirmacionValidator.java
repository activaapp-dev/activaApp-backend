package com.activaapp.usuario.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordConfirmacionValidator
        implements ConstraintValidator<PasswordConfirmacionValida, PasswordConfirmacion> {

    @Override
    public boolean isValid(PasswordConfirmacion value, ConstraintValidatorContext context) {
        if (value == null || value.password() == null || value.confirmacion() == null) {
            return true;
        }
        return value.password().equals(value.confirmacion());
    }
}
