package com.example.expensetracker.activities;

import com.example.expensetracker.R;
import com.example.expensetracker.models.User;
import com.example.expensetracker.utils.SecurityUtils;
import com.example.expensetracker.utils.ValidationException;
import com.example.expensetracker.utils.Validator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends BaseActivity {

    private TextInputLayout tilName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirm;
    private TextInputEditText etName;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirm;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_register;
    }

    @Override
    protected boolean requiresLogin() {
        return false;
    }

    @Override
    protected void initViews() {
        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_reg_email);
        tilPassword = findViewById(R.id.til_reg_password);
        tilConfirm = findViewById(R.id.til_confirm);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_reg_email);
        etPassword = findViewById(R.id.et_reg_password);
        etConfirm = findViewById(R.id.et_confirm);

        findViewById(R.id.btn_register).setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tv_go_login).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = textOf(etName);
        String email = textOf(etEmail);
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();
        boolean valid = true;

        try {
            Validator.validateName(name);
        } catch (ValidationException e) {
            tilName.setError(e.getMessage());
            valid = false;
        }
        try {
            Validator.validateEmail(email);
        } catch (ValidationException e) {
            tilEmail.setError(e.getMessage());
            valid = false;
        }
        try {
            Validator.validatePassword(password);
        } catch (ValidationException e) {
            tilPassword.setError(e.getMessage());
            valid = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Passwords do not match");
            valid = false;
        }
        if (!valid) {
            return;
        }

        if (db.emailExists(email)) {
            tilEmail.setError("This email is already registered");
            return;
        }

        User user = new User(name, email, SecurityUtils.hashPassword(password));
        long newId = db.addUser(user);
        if (newId == -1) {
            showMessage("Registration failed. Please try again.");
            return;
        }
        session.saveLogin((int) newId);
        openMain();
    }
}
