package com.example.expensetracker.interfaces;

/**
 * INTERFACE (Abstraction): anything that has a money value which affects the balance.
 * Income returns a positive value, Expense returns a negative value.
 */
public interface Calculable {
    double getSignedAmount();
}
