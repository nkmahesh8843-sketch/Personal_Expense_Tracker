package com.example.expensetracker.activities;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.adapters.TransactionAdapter;
import com.example.expensetracker.interfaces.OnTransactionActionListener;
import com.example.expensetracker.models.FinanceSummary;
import com.example.expensetracker.models.Transaction;
import com.example.expensetracker.models.User;
import com.example.expensetracker.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.Calendar;

/** Dashboard: balance, total income/expense and recent transactions. */
public class MainActivity extends BaseActivity {

    private TextView tvGreeting;
    private TextView tvBalance;
    private TextView tvIncome;
    private TextView tvExpense;
    private RecyclerView rvRecent;
    private View layoutEmpty;
    private TransactionAdapter adapter;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_main;
    }

    @Override
    protected void initViews() {
        setupBottomNav(R.id.nav_home);

        tvGreeting = findViewById(R.id.tv_greeting);
        tvBalance = findViewById(R.id.tv_balance);
        tvIncome = findViewById(R.id.tv_total_income);
        tvExpense = findViewById(R.id.tv_total_expense);
        rvRecent = findViewById(R.id.rv_recent);
        layoutEmpty = findViewById(R.id.layout_empty);

        // Anonymous class that implements the interface (delete button is hidden here)
        adapter = new TransactionAdapter(this, new ArrayList<>(), new OnTransactionActionListener() {
            @Override
            public void onItemClicked(Transaction transaction) {
                openEditor(transaction.getId());
            }

            @Override
            public void onDeleteClicked(Transaction transaction) {
                // not used on the dashboard
            }
        }, false);
        rvRecent.setLayoutManager(new LinearLayoutManager(this));
        rvRecent.setAdapter(adapter);
        rvRecent.setNestedScrollingEnabled(false);

        findViewById(R.id.fab_add).setOnClickListener(v -> openAdd(null));
        findViewById(R.id.btn_add_income).setOnClickListener(v -> openAdd(Transaction.TYPE_INCOME));
        findViewById(R.id.btn_add_expense).setOnClickListener(v -> openAdd(Transaction.TYPE_EXPENSE));
        findViewById(R.id.tv_see_all).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btn_load_demo).setOnClickListener(v -> {
            db.insertSampleData(session.getUserId());
            loadData();
        });
    }

    @Override
    protected void loadData() {
        User user = db.getUserById(session.getUserId());
        if (user == null) {
            session.logout();
            openLogin();
            return;
        }
        tvGreeting.setText(getGreeting() + ", " + user.getFirstName());

        ArrayList<Transaction> all = db.getTransactions(user.getId());
        FinanceSummary summary = new FinanceSummary(all);
        tvBalance.setText(CurrencyUtils.format(summary.getBalance()));
        tvIncome.setText(CurrencyUtils.format(summary.getTotalIncome()));
        tvExpense.setText(CurrencyUtils.format(summary.getTotalExpense()));

        adapter.setTransactions(db.getRecentTransactions(user.getId(), 5));
        boolean empty = all.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvRecent.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            return "Good morning";
        } else if (hour < 17) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    private void openAdd(String type) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        if (type != null) {
            intent.putExtra(AddTransactionActivity.EXTRA_TYPE, type);
        }
        startActivity(intent);
    }

    private void openEditor(int transactionId) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, transactionId);
        startActivity(intent);
    }
}
