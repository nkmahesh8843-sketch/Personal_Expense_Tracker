package com.example.expensetracker.utils;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers which user is logged in (stored in SharedPreferences). */
public class SessionManager {
    private static final String PREF_NAME = "expense_tracker_session";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveLogin(int userId) {
        preferences.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return getUserId() != -1;
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
