package com.example.expensetracker.models;

import java.util.ArrayList;

/**
 * Calculates totals from a list of transactions.
 * Shows POLYMORPHISM: the loop calls getType() / getSignedAmount() on Transaction
 * references without caring whether each object is Income or Expense.
 * Also shows CONSTRUCTOR OVERLOADING (three constructors).
 */
public class FinanceSummary {
    private double totalIncome;
    private double totalExpense;
    private double balance;

    public FinanceSummary() { }

    public FinanceSummary(double totalIncome, double totalExpense) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = totalIncome - totalExpense;
    }

    public FinanceSummary(ArrayList<Transaction> transactions) {
        for (Transaction t : transactions) {
            add(t);
        }
    }

    public void add(Transaction t) {
        if (Transaction.TYPE_INCOME.equals(t.getType())) {
            totalIncome += t.getAmount();
        } else {
            totalExpense += t.getAmount();
        }
        balance += t.getSignedAmount();
    }

    public double getTotalIncome() { return totalIncome; }

    public double getTotalExpense() { return totalExpense; }

    public double getBalance() { return balance; }
}
