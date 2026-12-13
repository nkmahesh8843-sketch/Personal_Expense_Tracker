package com.example.expensetracker.interfaces;

/**
 * INTERFACE (Abstraction): anything that can be shown as a row in a list.
 * Transaction implements this, so the adapter only depends on this contract.
 */
public interface Displayable {
    String getTitle();

    String getSubtitle();

    String getDisplayAmount();

    int getColorRes();

    int getIconRes();
}
