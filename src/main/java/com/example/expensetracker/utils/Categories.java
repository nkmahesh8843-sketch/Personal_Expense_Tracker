package com.example.expensetracker.utils;

import com.example.expensetracker.models.Transaction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;

/** Holds the category names for income and expense (uses ArrayList / LinkedHashSet). */
public class Categories {

    public static final String[] EXPENSE_CATEGORIES = {
            "Food", "Transport", "Shopping", "Bills",
            "Entertainment", "Health", "Education", "Other"
    };

    public static final String[] INCOME_CATEGORIES = {
            "Salary", "Pocket Money", "Freelance", "Gift", "Other"
    };

    private Categories() { }

    public static ArrayList<String> forType(String type) {
        if (Transaction.TYPE_INCOME.equals(type)) {
            return new ArrayList<>(Arrays.asList(INCOME_CATEGORIES));
        }
        return new ArrayList<>(Arrays.asList(EXPENSE_CATEGORIES));
    }

    /** All categories without duplicates (used by the History filter). */
    public static ArrayList<String> all() {
        LinkedHashSet<String> set = new LinkedHashSet<>(Arrays.asList(EXPENSE_CATEGORIES));
        set.addAll(Arrays.asList(INCOME_CATEGORIES));
        return new ArrayList<>(set);
    }
}
