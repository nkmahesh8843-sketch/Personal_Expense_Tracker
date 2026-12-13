package com.example.expensetracker.activities;

import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.example.expensetracker.R;
import com.example.expensetracker.models.User;
import com.example.expensetracker.utils.DateUtils;
import com.example.expensetracker.utils.ValidationException;
import com.example.expensetracker.utils.Validator;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Shows user information, lets the user edit the name, logout, or delete the account. */
public class ProfileActivity extends BaseActivity {

    private TextView tvAvatar;
    private TextView tvName;
    private TextView tvEmail;
    private TextView tvMemberSince;
    private TextView tvTotalTx;
    private User currentUser;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_profile;
    }

    @Override
    protected void initViews() {
        setupBottomNav(R.id.nav_profile);

        tvAvatar = findViewById(R.id.tv_avatar);
        tvName = findViewById(R.id.tv_profile_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvMemberSince = findViewById(R.id.tv_member_since);
        tvTotalTx = findViewById(R.id.tv_total_tx);

        findViewById(R.id.btn_edit_name).setOnClickListener(v -> showEditNameDialog());
        findViewById(R.id.btn_load_sample).setOnClickListener(v -> {
            db.insertSampleData(session.getUserId());
            showMessage("Sample transactions added");
            loadData();
        });
        findViewById(R.id.btn_logout).setOnClickListener(v -> confirmLogout());
        findViewById(R.id.btn_delete_account).setOnClickListener(v -> confirmDeleteAccount());
    }

    @Override
    protected void loadData() {
        currentUser = db.getUserById(session.getUserId());
        if (currentUser == null) {
            session.logout();
            openLogin();
            return;
        }
        tvAvatar.setText(currentUser.getInitial());
        tvName.setText(currentUser.getFullName());
        tvEmail.setText(currentUser.getEmail());
        tvMemberSince.setText(DateUtils.formatForDisplay(currentUser.getCreatedAt()));
        tvTotalTx.setText(String.valueOf(db.countTransactions(currentUser.getId())));
    }

    private void showEditNameDialog() {
        final EditText input = new EditText(this);
        input.setText(currentUser.getFullName());
        input.setSingleLine(true);
        input.setSelection(input.getText().length());

        FrameLayout container = new FrameLayout(this);
        int margin = (int) (20 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(margin, margin / 2, margin, 0);
        input.setLayoutParams(params);
        container.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit name")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    try {
                        Validator.validateName(newName);
                        currentUser.setFullName(newName);
                        db.updateUser(currentUser);
                        showMessage("Name updated");
                        loadData();
                    } catch (ValidationException e) {
                        showMessage(e.getMessage());
                    }
                })
                .show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Do you want to logout?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (dialog, which) -> {
                    session.logout();
                    openLogin();
                })
                .show();
    }

    private void confirmDeleteAccount() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete account?")
                .setMessage("This permanently deletes your account and all your transactions.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteUser(currentUser.getId());
                    session.logout();
                    openLogin();
                })
                .show();
    }
}
