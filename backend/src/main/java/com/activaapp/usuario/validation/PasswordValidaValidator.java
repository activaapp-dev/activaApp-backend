package com.activaapp.usuario.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidaValidator implements ConstraintValidator<PasswordValida, String> {

    private static final int LONGITUD_MINIMA = 8;
    private static final int CATEGORIAS_MINIMAS = 3;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        if (value.length() < LONGITUD_MINIMA) {
            return false;
        }

        int categorias = 0;
        if (value.chars().anyMatch(Character::isLowerCase)) {
            categorias++;
        }
        if (value.chars().anyMatch(Character::isUpperCase)) {
            categorias++;
        }
        if (value.chars().anyMatch(Character::isDigit)) {
            categorias++;
        }
        if (value.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) {
            categorias++;
        }
        return categorias >= CATEGORIAS_MINIMAS;
    }
}
