package com.example.expensetracker.activities;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.expensetracker.R;
import com.example.expensetracker.models.Transaction;
import com.example.expensetracker.utils.CategoryChartView;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Calendar;
import java.util.LinkedHashMap;

/** Monthly income, expenses, remaining balance and category-wise expense chart. */
public class AnalyticsActivity extends BaseActivity {

    private final Calendar month = Calendar.getInstance();

    private TextView tvMonth;
    private TextView tvIncome;
    private TextView tvExpense;
    private TextView tvBalance;
    private TextView tvSummary;
    private TextView tvChartEmpty;
    private ImageButton btnNext;
    private LinearProgressIndicator progressSpend;
    private CategoryChartView chart;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_analytics;
    }

    @Override
    protected void initViews() {
        setupBottomNav(R.id.nav_analytics);
        month.set(Calendar.DAY_OF_MONTH, 1);

        tvMonth = findViewById(R.id.tv_month);
        tvIncome = findViewById(R.id.tv_month_income);
        tvExpense = findViewById(R.id.tv_month_expense);
        tvBalance = findViewById(R.id.tv_month_balance);
        tvSummary = findViewById(R.id.tv_spend_summary);
        tvChartEmpty = findViewById(R.id.tv_chart_empty);
        btnNext = findViewById(R.id.btn_next_month);
        progressSpend = findViewById(R.id.progress_spend);
        chart = findViewById(R.id.chart_category);

        findViewById(R.id.btn_prev_month).setOnClickListener(v -> {
            month.add(Calendar.MONTH, -1);
            loadData();
        });
        btnNext.setOnClickListener(v -> {
            if (!isCurrentMonth()) {
                month.add(Calendar.MONTH, 1);
                loadData();
            }
        });
    }

    private boolean isCurrentMonth() {
        return DateUtils.monthKey(month).equals(DateUtils.monthKey(Calendar.getInstance()));
    }

    @Override
    protected void loadData() {
        int userId = session.getUserId();
        String monthKey = DateUtils.monthKey(month);
        tvMonth.setText(DateUtils.monthLabel(month));
        btnNext.setAlpha(isCurrentMonth() ? 0.3f : 1f);

        double income = db.getTotal(userId, Transaction.TYPE_INCOME, monthKey);
        double expense = db.getTotal(userId, Transaction.TYPE_EXPENSE, monthKey);
        double balance = income - expense;

        tvIncome.setText(CurrencyUtils.format(income));
        tvExpense.setText(CurrencyUtils.format(expense));
        tvBalance.setText(CurrencyUtils.format(balance));
        tvBalance.setTextColor(ContextCompat.getColor(this,
                balance >= 0 ? R.color.income_green : R.color.expense_red));

        // Spending progress bar
        int percent;
        if (income > 0) {
            percent = (int) Math.min(100L, Math.round(expense / income * 100));
        } else {
            percent = expense > 0 ? 100 : 0;
        }
        progressSpend.setProgressCompat(percent, true);
        if (income == 0 && expense == 0) {
            tvSummary.setText("No activity this month");
        } else if (income == 0) {
            tvSummary.setText("No income recorded this month");
        } else {
            tvSummary.setText("You spent " + percent + "% of this month's income");
        }

        // Category-wise chart
        LinkedHashMap<String, Double> totals =
                db.getCategoryTotals(userId, Transaction.TYPE_EXPENSE, monthKey);
        chart.setData(totals);
        boolean empty = totals.isEmpty();
        chart.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvChartEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }
}
