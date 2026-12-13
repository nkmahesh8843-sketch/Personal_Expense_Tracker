package com.example.expensetracker.utils;

import android.util.Patterns;

/**
 * Basic input validation. Every method throws ValidationException on bad input.
 * Contains METHOD OVERLOADING: validateNotEmpty(value) and validateNotEmpty(value, fieldName).
 */
public class Validator {

    private Validator() { }

    public static void validateNotEmpty(String value) throws ValidationException {
        validateNotEmpty(value, "This field");
    }

    public static void validateNotEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    public static void validateName(String name) throws ValidationException {
        validateNotEmpty(name, "Name");
        if (name.trim().length() < 3) {
            throw new ValidationException("Name must be at least 3 characters");
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        validateNotEmpty(email, "Email");
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            throw new ValidationException("Enter a valid email address");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        validateNotEmpty(password, "Password");
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isLetter(ch)) {
                hasLetter = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new ValidationException("Password must contain letters and digits");
        }
    }

    /** Converts text to a positive amount or throws ValidationException. */
    public static double validateAmount(String text) throws ValidationException {
        validateNotEmpty(text, "Amount");
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Enter a valid amount");
        }
        if (value <= 0) {
            throw new ValidationException("Amount must be greater than 0");
        }
        if (value > 100000000) {
            throw new ValidationException("Amount is too large");
        }
        return value;
    }
}
