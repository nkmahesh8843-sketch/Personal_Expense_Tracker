package com.example.expensetracker.utils;

/**
 * Custom checked exception thrown by Validator when user input is wrong.
 * EXCEPTION HANDLING: activities catch it and show the message to the user.
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
