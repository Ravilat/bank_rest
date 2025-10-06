package com.example.bankcards.service.validator;

public final class PasswordValidator {

    private PasswordValidator() {
    }

    public static void validatePassword(String password) {
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        if ((!password.matches(".*[A-Z].*")) ||
                (!password.matches(".*[a-z].*")) ||
                (!password.matches(".*\\d.*"))) {
            throw new IllegalArgumentException("Password must contain upper, lower and digit character");
        }
        if (password.contains(" ")) {
            throw new IllegalArgumentException("Password must not contain spaces");
        }
    }
}
