package com.example.expensetracker.models;

import com.example.expensetracker.R;
import com.example.expensetracker.utils.CurrencyUtils;

/**
 * INHERITANCE: Income "is a" Transaction.
 * POLYMORPHISM / METHOD OVERRIDING: it overrides the methods in its own way
 * (positive amount, green colour, "+" sign, down-arrow icon).
 */
public class Income extends Transaction {

    public Income() {
        super();
    }

    public Income(double amount, String category, String description, String date) {
        super(amount, category, description, date);
    }

    public Income(int id, int userId, double amount, String category,
                  String description, String date) {
        super(id, userId, amount, category, description, date);
    }

    @Override
    public String getType() {
        return TYPE_INCOME;
    }

    @Override
    public double getSignedAmount() {
        return getAmount(); // income increases the balance
    }

    @Override
    public String getDisplayAmount() {
        return "+ " + CurrencyUtils.format(getAmount());
    }

    @Override
    public int getColorRes() {
        return R.color.income_green;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_arrow_downward;
    }
}
