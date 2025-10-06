package com.example.bankcards.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class RoleValidator implements ConstraintValidator<ValidRole, String> {

    private final Set<String> roles = Set.of("ADMIN", "USER", "admin", "user");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || roles.contains(value);
    }
}
