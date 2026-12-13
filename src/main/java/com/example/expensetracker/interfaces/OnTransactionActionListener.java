package com.example.expensetracker.interfaces;

import com.example.expensetracker.models.Transaction;

/**
 * INTERFACE used as a callback: the adapter tells the Activity what the user tapped.
 */
public interface OnTransactionActionListener {
    void onItemClicked(Transaction transaction);

    void onDeleteClicked(Transaction transaction);
}
