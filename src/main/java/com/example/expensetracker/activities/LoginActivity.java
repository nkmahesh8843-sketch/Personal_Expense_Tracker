package com.example.expensetracker.activities;

import android.content.Intent;

import com.example.expensetracker.R;
import com.example.expensetracker.models.User;
import com.example.expensetracker.utils.SecurityUtils;
import com.example.expensetracker.utils.ValidationException;
import com.example.expensetracker.utils.Validator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends BaseActivity {

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_login;
    }

    @Override
    protected boolean requiresLogin() {
        return false; // the login screen is open to everyone
    }

    @Override
    protected void initViews() {
        if (session.isLoggedIn()) {
            openMain();
            return;
        }
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);

        findViewById(R.id.btn_login).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tv_go_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);
        String email = textOf(etEmail);
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        boolean valid = true;

        try {
            Validator.validateEmail(email);
        } catch (ValidationException e) {
            tilEmail.setError(e.getMessage());
            valid = false;
        }
        try {
            Validator.validateNotEmpty(password, "Password");
        } catch (ValidationException e) {
            tilPassword.setError(e.getMessage());
            valid = false;
        }
        if (!valid) {
            return;
        }

        User user = db.loginUser(email, SecurityUtils.hashPassword(password));
        if (user == null) {
            tilPassword.setError("Invalid email or password");
            return;
        }
        session.saveLogin(user.getId());
        openMain();
    }
}
