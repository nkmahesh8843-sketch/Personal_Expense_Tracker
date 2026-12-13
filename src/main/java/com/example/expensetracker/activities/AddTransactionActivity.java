package com.example.expensetracker.activities;

import android.app.DatePickerDialog;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.example.expensetracker.R;
import com.example.expensetracker.models.Transaction;
import com.example.expensetracker.utils.Categories;
import com.example.expensetracker.utils.DateUtils;
import com.example.expensetracker.utils.TransactionFactory;
import com.example.expensetracker.utils.ValidationException;
import com.example.expensetracker.utils.Validator;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;

/** Adds a new transaction, or edits an existing one when EXTRA_TRANSACTION_ID is passed. */
public class AddTransactionActivity extends BaseActivity {

    public static final String EXTRA_TRANSACTION_ID = "transaction_id";
    public static final String EXTRA_TYPE = "transaction_type";

    private MaterialToolbar toolbar;
    private MaterialButtonToggleGroup toggleType;
    private TextInputEditText etAmount;
    private TextInputEditText etDescription;
    private TextInputEditText etDate;
    private TextInputLayout tilAmount;
    private TextInputLayout tilCategory;
    private TextInputLayout tilDate;
    private MaterialAutoCompleteTextView actvCategory;

    private String currentType = Transaction.TYPE_EXPENSE;
    private String selectedDate = DateUtils.today();
    private int editingId = -1;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_add_transaction;
    }

    @Override
    protected void initViews() {
        toolbar = findViewById(R.id.toolbar);
        toggleType = findViewById(R.id.toggle_type);
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        etDate = findViewById(R.id.et_date);
        tilAmount = findViewById(R.id.til_amount);
        tilCategory = findViewById(R.id.til_category);
        tilDate = findViewById(R.id.til_date);
        actvCategory = findViewById(R.id.actv_category);

        toolbar.setNavigationOnClickListener(v -> finish());

        toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            currentType = (checkedId == R.id.btn_type_income)
                    ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE;
            refreshCategoryList();
        });

        etDate.setOnClickListener(v -> showDatePicker());
        tilDate.setEndIconOnClickListener(v -> showDatePicker());
        findViewById(R.id.btn_save).setOnClickListener(v -> saveTransaction());

        editingId = getIntent().getIntExtra(EXTRA_TRANSACTION_ID, -1);
        if (editingId != -1) {
            loadForEditing();
        } else {
            String startType = getIntent().getStringExtra(EXTRA_TYPE);
            toggleType.check(Transaction.TYPE_INCOME.equals(startType)
                    ? R.id.btn_type_income : R.id.btn_type_expense);
            etDate.setText(DateUtils.formatForDisplay(selectedDate));
        }
    }

    private void loadForEditing() {
        Transaction t = db.getTransactionById(editingId);
        if (t == null || t.getUserId() != session.getUserId()) {
            Toast.makeText(this, "Transaction not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        toolbar.setTitle("Edit Transaction");
        toggleType.check(Transaction.TYPE_INCOME.equals(t.getType())
                ? R.id.btn_type_income : R.id.btn_type_expense);
        etAmount.setText(String.valueOf(t.getAmount()));
        actvCategory.setText(t.getCategory(), false);
        etDescription.setText(t.getDescription());
        selectedDate = t.getDate();
        etDate.setText(DateUtils.formatForDisplay(selectedDate));
    }

    private void refreshCategoryList() {
        ArrayList<String> items = Categories.forType(currentType);
        actvCategory.setAdapter(new ArrayAdapter<>(this, R.layout.item_dropdown, items));
        if (!items.contains(textOf(actvCategory))) {
            actvCategory.setText("", false);
        }
    }

    private void showDatePicker() {
        Calendar c = DateUtils.fromStorage(selectedDate);
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = DateUtils.toStorage(year, month, day);
            etDate.setText(DateUtils.formatForDisplay(selectedDate));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void saveTransaction() {
        tilAmount.setError(null);
        tilCategory.setError(null);
        boolean valid = true;
        double amount = 0;

        try {
            amount = Validator.validateAmount(textOf(etAmount));
        } catch (ValidationException e) {
            tilAmount.setError(e.getMessage());
            valid = false;
        }
        String category = textOf(actvCategory);
        try {
            Validator.validateNotEmpty(category, "Category");
        } catch (ValidationException e) {
            tilCategory.setError(e.getMessage());
            valid = false;
        }
        if (!valid) {
            return;
        }

        // Polymorphism: we get a Transaction, the factory decides if it is Income or Expense
        Transaction transaction = TransactionFactory.create(currentType,
                editingId == -1 ? 0 : editingId, session.getUserId(), amount,
                category, textOf(etDescription), selectedDate);

        boolean success;
        if (editingId == -1) {
            success = db.addTransaction(transaction) != -1;
        } else {
            success = db.updateTransaction(transaction) > 0;
        }

        if (success) {
            Toast.makeText(this, editingId == -1 ? "Transaction saved" : "Transaction updated",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            showMessage("Could not save the transaction");
        }
    }
}
