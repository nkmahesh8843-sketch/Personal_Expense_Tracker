package com.example.expensetracker.utils;

import java.util.Locale;

/** Formats money values. Uses METHOD OVERLOADING (two versions of format). */
public class CurrencyUtils {
    private static final String SYMBOL = "\u20B9"; // Indian Rupee sign

    private CurrencyUtils() { }

    /** Example: 1234.5 -> "₹1,234.50" */
    public static String format(double amount) {
        return format(amount, true);
    }

    /** Overloaded version: choose whether to show decimals. */
    public static String format(double amount, boolean showDecimals) {
        String pattern = showDecimals ? "%,.2f" : "%,.0f";
        String text = String.format(Locale.US, pattern, Math.abs(amount));
        return (amount < 0 ? "-" : "") + SYMBOL + text;
    }
}
