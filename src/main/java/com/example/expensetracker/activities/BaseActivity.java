package com.example.expensetracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.R;
import com.example.expensetracker.database.DatabaseHelper;
import com.example.expensetracker.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

/**
 * ABSTRACTION + INHERITANCE: common code for every screen lives here.
 * Subclasses must implement getLayoutId() and initViews() (abstract methods)
 * and may override loadData() and requiresLogin().
 * This is the "template method" idea: onCreate() defines the steps, subclasses fill them in.
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected DatabaseHelper db;
    protected SessionManager session;
    private boolean viewsReady = false;

    /** Which XML layout this screen uses. */
    protected abstract int getLayoutId();

    /** Find views and set click listeners. */
    protected abstract void initViews();

    /** Load data from the database and show it. Called every time the screen is shown. */
    protected void loadData() { }

    /** Login/Register screens override this and return false. */
    protected boolean requiresLogin() {
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DatabaseHelper(getApplicationContext());
        session = new SessionManager(getApplicationContext());

        if (requiresLogin() && !session.isLoggedIn()) {
            openLogin();
            return;
        }
        setContentView(getLayoutId());
        initViews();
        viewsReady = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewsReady) {
            loadData();
        }
    }

    protected void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    protected void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    protected void showMessage(String message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    /** Safe way to read text from an EditText / TextView. */
    protected String textOf(TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    /** Connects the bottom navigation bar of the 4 main screens. */
    protected void setupBottomNav(final int selectedItemId) {
        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(selectedItemId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) {
                return true;
            }
            Class<?> target;
            if (id == R.id.nav_home) {
                target = MainActivity.class;
            } else if (id == R.id.nav_history) {
                target = HistoryActivity.class;
            } else if (id == R.id.nav_analytics) {
                target = AnalyticsActivity.class;
            } else {
                target = ProfileActivity.class;
            }

            Intent intent = new Intent(this, target);
            if (target == MainActivity.class) {
                // go back to the existing Home screen and close everything above it
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            } else {
                startActivity(intent);
                if (!(this instanceof MainActivity)) {
                    finish();
                }
            }
            overridePendingTransition(0, 0);
            return true;
        });
    }
}
