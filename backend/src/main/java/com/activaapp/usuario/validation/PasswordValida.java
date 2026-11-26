package com.activaapp.usuario.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PasswordValidaValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordValida {
    String message() default "La contraseña debe tener al menos 8 caracteres e incluir al menos 3 de las 4 categorías: mayúsculas, minúsculas, números y caracteres especiales.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
