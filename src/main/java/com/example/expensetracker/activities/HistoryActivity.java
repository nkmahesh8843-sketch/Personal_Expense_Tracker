package com.example.expensetracker.activities;

import android.content.Intent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.adapters.TransactionAdapter;
import com.example.expensetracker.interfaces.OnTransactionActionListener;
import com.example.expensetracker.models.FinanceSummary;
import com.example.expensetracker.models.Transaction;
import com.example.expensetracker.utils.Categories;
import com.example.expensetracker.utils.CurrencyUtils;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;

/**
 * Transaction history: separate Income / Expense tabs, category filter, edit and delete.
 * This Activity itself implements the OnTransactionActionListener interface.
 */
public class HistoryActivity extends BaseActivity implements OnTransactionActionListener {

    private static final String ALL_CATEGORIES = "All Categories";

    private RecyclerView rvHistory;
    private TextView tvEmpty;
    private TextView tvIncome;
    private TextView tvExpense;
    private TextView tvCount;
    private TransactionAdapter adapter;

    private String filterType = null;      // null = both income and expense
    private String filterCategory = null;  // null = all categories

    @Override
    protected int getLayoutId() {
        return R.layout.activity_history;
    }

    @Override
    protected void initViews() {
        setupBottomNav(R.id.nav_history);

        rvHistory = findViewById(R.id.rv_history);
        tvEmpty = findViewById(R.id.tv_hist_empty);
        tvIncome = findViewById(R.id.tv_hist_income);
        tvExpense = findViewById(R.id.tv_hist_expense);
        tvCount = findViewById(R.id.tv_count);

        adapter = new TransactionAdapter(this, new ArrayList<>(), this);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);

        // Category dropdown
        ArrayList<String> items = new ArrayList<>();
        items.add(ALL_CATEGORIES);
        items.addAll(Categories.all());
        MaterialAutoCompleteTextView actvFilter = findViewById(R.id.actv_filter_category);
        actvFilter.setAdapter(new ArrayAdapter<>(this, R.layout.item_dropdown, items));
        actvFilter.setText(ALL_CATEGORIES, false);
        actvFilter.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            filterCategory = ALL_CATEGORIES.equals(selected) ? null : selected;
            loadData();
        });

        // All / Income / Expense toggle
        MaterialButtonToggleGroup toggle = findViewById(R.id.toggle_filter);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.btn_filter_income) {
                filterType = Transaction.TYPE_INCOME;
            } else if (checkedId == R.id.btn_filter_expense) {
                filterType = Transaction.TYPE_EXPENSE;
            } else {
                filterType = null;
            }
            loadData();
        });
        toggle.check(R.id.btn_filter_all);

        findViewById(R.id.fab_add_hist).setOnClickListener(v ->
                startActivity(new Intent(this, AddTransactionActivity.class)));
    }

    @Override
    protected void loadData() {
        ArrayList<Transaction> list =
                db.getTransactions(session.getUserId(), filterType, filterCategory);
        adapter.setTransactions(list);

        FinanceSummary summary = new FinanceSummary(list);
        tvIncome.setText(CurrencyUtils.format(summary.getTotalIncome()));
        tvExpense.setText(CurrencyUtils.format(summary.getTotalExpense()));
        tvCount.setText(list.size() + (list.size() == 1 ? " transaction" : " transactions"));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ----- OnTransactionActionListener -----
    @Override
    public void onItemClicked(Transaction transaction) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, transaction.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClicked(final Transaction transaction) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete transaction?")
                .setMessage(transaction.getTitle() + "  (" + transaction.getDisplayAmount() + ")")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (db.deleteTransaction(transaction.getId()) > 0) {
                        showMessage("Transaction deleted");
                        loadData();
                    }
                })
                .show();
    }
}
