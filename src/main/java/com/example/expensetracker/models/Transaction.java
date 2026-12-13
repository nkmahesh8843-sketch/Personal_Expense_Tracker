package com.example.expensetracker.models;

import com.example.expensetracker.interfaces.Calculable;
import com.example.expensetracker.interfaces.Displayable;
import com.example.expensetracker.utils.DateUtils;

/**
 * ABSTRACTION: Transaction is an abstract class - you cannot create "just a Transaction".
 * It holds the common data (ENCAPSULATION: private fields + getters/setters) and
 * declares abstract methods that Income and Expense MUST implement (INHERITANCE).
 *
 * It also implements two interfaces: Displayable and Calculable.
 */
public abstract class Transaction implements Displayable, Calculable {

    public static final String TYPE_INCOME = "INCOME";
    public static final String TYPE_EXPENSE = "EXPENSE";

    private int id;
    private int userId;
    private double amount;
    private String category;
    private String description;
    private String date; // stored as yyyy-MM-dd

    // ----- CONSTRUCTOR OVERLOADING -----
    public Transaction() { }

    public Transaction(double amount, String category, String description, String date) {
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    public Transaction(int id, int userId, double amount, String category,
                       String description, String date) {
        this(amount, category, description, date); // constructor chaining
        this.id = id;
        this.userId = userId;
    }

    // ----- ABSTRACT METHOD: each subclass decides its own type -----
    public abstract String getType();

    // ----- Methods shared by every transaction -----
    @Override
    public String getTitle() {
        if (description == null || description.trim().isEmpty()) {
            return category;
        }
        return description;
    }

    @Override
    public String getSubtitle() {
        return category + "  \u2022  " + DateUtils.formatForDisplay(date);
    }

    // ----- Getters and setters (ENCAPSULATION) -----
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }

    public void setUserId(int userId) { this.userId = userId; }

    public double getAmount() { return amount; }

    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }

    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }

    public void setDate(String date) { this.date = date; }

    @Override
    public String toString() {
        return getType() + "{id=" + id + ", amount=" + amount + ", category=" + category
                + ", date=" + date + "}";
    }
}
