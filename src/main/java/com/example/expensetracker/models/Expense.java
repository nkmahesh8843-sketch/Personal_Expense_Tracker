package com.example.expensetracker.models;

import com.example.expensetracker.R;
import com.example.expensetracker.utils.CurrencyUtils;

/**
 * INHERITANCE: Expense "is a" Transaction.
 * POLYMORPHISM / METHOD OVERRIDING: same method names as Income, different behaviour
 * (negative amount, red colour, "-" sign, up-arrow icon).
 */
public class Expense extends Transaction {

    public Expense() {
        super();
    }

    public Expense(double amount, String category, String description, String date) {
        super(amount, category, description, date);
    }

    public Expense(int id, int userId, double amount, String category,
                   String description, String date) {
        super(id, userId, amount, category, description, date);
    }

    @Override
    public String getType() {
        return TYPE_EXPENSE;
    }

    @Override
    public double getSignedAmount() {
        return -getAmount(); // expense decreases the balance
    }

    @Override
    public String getDisplayAmount() {
        return "- " + CurrencyUtils.format(getAmount());
    }

    @Override
    public int getColorRes() {
        return R.color.expense_red;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_arrow_upward;
    }
}
