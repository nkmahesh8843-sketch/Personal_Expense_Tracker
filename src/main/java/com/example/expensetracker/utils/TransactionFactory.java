package com.example.expensetracker.utils;

import com.example.expensetracker.models.Expense;
import com.example.expensetracker.models.Income;
import com.example.expensetracker.models.Transaction;

/**
 * POLYMORPHISM in action: callers get a "Transaction" reference, but the real object
 * is an Income or an Expense depending on the type text.
 */
public class TransactionFactory {

    private TransactionFactory() { }

    public static Transaction create(String type, int id, int userId, double amount,
                                     String category, String description, String date) {
        if (Transaction.TYPE_INCOME.equals(type)) {
            return new Income(id, userId, amount, category, description, date);
        } else if (Transaction.TYPE_EXPENSE.equals(type)) {
            return new Expense(id, userId, amount, category, description, date);
        }
        throw new IllegalArgumentException("Unknown transaction type: " + type);
    }
}
