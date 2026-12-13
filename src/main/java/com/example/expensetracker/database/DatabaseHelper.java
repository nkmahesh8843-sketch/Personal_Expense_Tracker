package com.example.expensetracker.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.expensetracker.models.Transaction;
import com.example.expensetracker.models.User;
import com.example.expensetracker.utils.DateUtils;
import com.example.expensetracker.utils.SecurityUtils;
import com.example.expensetracker.utils.TransactionFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * All SQLite work lives here (CRUD for users and transactions).
 * Creates a demo account (demo@expense.com / Demo@123) with sample data on first run.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "expense_tracker.db";
    private static final int DATABASE_VERSION = 1;

    // Table: users
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_FULL_NAME = "full_name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD_HASH = "password_hash";
    public static final String COL_CREATED_AT = "created_at";

    // Table: transactions
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_TYPE = "type";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DATE = "date";

    public static final String DEMO_EMAIL = "demo@expense.com";
    public static final String DEMO_PASSWORD = "Demo@123";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FULL_NAME + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD_HASH + " TEXT NOT NULL, "
                + COL_CREATED_AT + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_TRANSACTIONS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_ID + " INTEGER NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_AMOUNT + " REAL NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_DATE + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " + TABLE_USERS
                + "(" + COL_ID + ") ON DELETE CASCADE)");

        createDemoAccount(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // =====================================================================
    //  USERS  (Create / Read / Update / Delete)
    // =====================================================================

    /** CREATE: returns the new user id, or -1 if it failed (e.g. email already exists). */
    public long addUser(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FULL_NAME, user.getFullName().trim());
        values.put(COL_EMAIL, user.getEmail().trim().toLowerCase(Locale.ROOT));
        values.put(COL_PASSWORD_HASH, user.getPasswordHash());
        values.put(COL_CREATED_AT,
                user.getCreatedAt() == null ? DateUtils.today() : user.getCreatedAt());
        try {
            return db.insertOrThrow(TABLE_USERS, null, values);
        } catch (SQLiteException e) {
            return -1;
        }
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_USERS, new String[]{COL_ID}, COL_EMAIL + " = ?",
                new String[]{email.trim().toLowerCase(Locale.ROOT)}, null, null, null)) {
            return c.moveToFirst();
        }
    }

    /** READ: returns the user if email + password hash match, otherwise null. */
    public User loginUser(String email, String passwordHash) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_USERS, null,
                COL_EMAIL + " = ? AND " + COL_PASSWORD_HASH + " = ?",
                new String[]{email.trim().toLowerCase(Locale.ROOT), passwordHash},
                null, null, null)) {
            if (c.moveToFirst()) {
                return cursorToUser(c);
            }
            return null;
        }
    }

    public User getUserById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_USERS, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            if (c.moveToFirst()) {
                return cursorToUser(c);
            }
            return null;
        }
    }

    /** UPDATE: returns number of rows changed. */
    public int updateUser(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FULL_NAME, user.getFullName().trim());
        values.put(COL_EMAIL, user.getEmail().trim().toLowerCase(Locale.ROOT));
        values.put(COL_PASSWORD_HASH, user.getPasswordHash());
        return db.update(TABLE_USERS, values, COL_ID + " = ?",
                new String[]{String.valueOf(user.getId())});
    }

    /** DELETE: removes the user and all of their transactions. */
    public int deleteUser(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_TRANSACTIONS, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        return db.delete(TABLE_USERS, COL_ID + " = ?", new String[]{String.valueOf(userId)});
    }

    private User cursorToUser(Cursor c) {
        return new User(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_FULL_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                c.getString(c.getColumnIndexOrThrow(COL_PASSWORD_HASH)),
                c.getString(c.getColumnIndexOrThrow(COL_CREATED_AT)));
    }

    // =====================================================================
    //  TRANSACTIONS  (Create / Read / Update / Delete)
    // =====================================================================

    /** CREATE */
    public long addTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            return db.insertOrThrow(TABLE_TRANSACTIONS, null, toValues(t));
        } catch (SQLiteException e) {
            return -1;
        }
    }

    /** READ (overload 1): every transaction of a user, newest first. */
    public ArrayList<Transaction> getTransactions(int userId) {
        return getTransactions(userId, null, null);
    }

    /** READ (overload 2): optional filters. Pass null for "no filter". */
    public ArrayList<Transaction> getTransactions(int userId, String type, String category) {
        StringBuilder selection = new StringBuilder(COL_USER_ID + " = ?");
        ArrayList<String> args = new ArrayList<>();
        args.add(String.valueOf(userId));
        if (type != null) {
            selection.append(" AND ").append(COL_TYPE).append(" = ?");
            args.add(type);
        }
        if (category != null) {
            selection.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(category);
        }
        return queryTransactions(selection.toString(), args.toArray(new String[0]), null);
    }

    public ArrayList<Transaction> getRecentTransactions(int userId, int limit) {
        return queryTransactions(COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, String.valueOf(limit));
    }

    public Transaction getTransactionById(int id) {
        ArrayList<Transaction> list = queryTransactions(COL_ID + " = ?",
                new String[]{String.valueOf(id)}, "1");
        return list.isEmpty() ? null : list.get(0);
    }

    /** UPDATE: returns number of rows changed. */
    public int updateTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_TRANSACTIONS, toValues(t), COL_ID + " = ?",
                new String[]{String.valueOf(t.getId())});
    }

    /** DELETE: returns number of rows removed. */
    public int deleteTransaction(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_TRANSACTIONS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int countTransactions(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TRANSACTIONS
                + " WHERE " + COL_USER_ID + " = ?", new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ---------------------------------------------------------------------
    //  Aggregate queries used by Analytics
    // ---------------------------------------------------------------------

    /** Total of one type for ALL time. */
    public double getTotal(int userId, String type) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM "
                        + TABLE_TRANSACTIONS + " WHERE " + COL_USER_ID + " = ? AND "
                        + COL_TYPE + " = ?",
                new String[]{String.valueOf(userId), type})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    /** Overloaded: total of one type for one month (monthKey like "2026-12"). */
    public double getTotal(int userId, String type, String monthKey) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM "
                        + TABLE_TRANSACTIONS + " WHERE " + COL_USER_ID + " = ? AND "
                        + COL_TYPE + " = ? AND " + COL_DATE + " LIKE ?",
                new String[]{String.valueOf(userId), type, monthKey + "%"})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    /** Category -> total amount for one month, biggest first (LinkedHashMap keeps order). */
    public LinkedHashMap<String, Double> getCategoryTotals(int userId, String type,
                                                           String monthKey) {
        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT " + COL_CATEGORY + ", SUM(" + COL_AMOUNT
                        + ") AS total FROM " + TABLE_TRANSACTIONS + " WHERE " + COL_USER_ID
                        + " = ? AND " + COL_TYPE + " = ? AND " + COL_DATE + " LIKE ? GROUP BY "
                        + COL_CATEGORY + " ORDER BY total DESC",
                new String[]{String.valueOf(userId), type, monthKey + "%"})) {
            while (c.moveToNext()) {
                map.put(c.getString(0), c.getDouble(1));
            }
        }
        return map;
    }

    // ---------------------------------------------------------------------
    //  Sample data
    // ---------------------------------------------------------------------

    /** Public version: adds demo transactions for the given user. */
    public void insertSampleData(int userId) {
        insertSampleData(getWritableDatabase(), userId);
    }

    /** Overloaded private version used while the database is being created. */
    private void insertSampleData(SQLiteDatabase db, int userId) {
        Object[][] samples = {
                {Transaction.TYPE_INCOME, 30000.0, "Salary", "Internship stipend", 3},
                {Transaction.TYPE_INCOME, 5000.0, "Pocket Money", "Pocket money from home", 5},
                {Transaction.TYPE_INCOME, 8000.0, "Freelance", "Website design gig", 12},
                {Transaction.TYPE_INCOME, 1500.0, "Gift", "Birthday gift", 20},
                {Transaction.TYPE_INCOME, 30000.0, "Salary", "Internship stipend", 35},
                {Transaction.TYPE_EXPENSE, 450.0, "Food", "Lunch at canteen", 0},
                {Transaction.TYPE_EXPENSE, 120.0, "Transport", "Metro recharge", 1},
                {Transaction.TYPE_EXPENSE, 2499.0, "Shopping", "New headphones", 4},
                {Transaction.TYPE_EXPENSE, 799.0, "Bills", "Mobile recharge", 6},
                {Transaction.TYPE_EXPENSE, 650.0, "Entertainment", "Movie night", 8},
                {Transaction.TYPE_EXPENSE, 1200.0, "Education", "Online course", 10},
                {Transaction.TYPE_EXPENSE, 350.0, "Health", "Pharmacy", 14},
                {Transaction.TYPE_EXPENSE, 1800.0, "Food", "Groceries", 16},
                {Transaction.TYPE_EXPENSE, 600.0, "Transport", "Cab to airport", 22},
                {Transaction.TYPE_EXPENSE, 999.0, "Entertainment", "OTT subscription", 28},
                {Transaction.TYPE_EXPENSE, 2200.0, "Food", "Dining with friends", 33},
                {Transaction.TYPE_EXPENSE, 3500.0, "Bills", "Wi-Fi and electricity", 38}
        };
        for (Object[] row : samples) {
            Transaction t = TransactionFactory.create((String) row[0], 0, userId,
                    (Double) row[1], (String) row[2], (String) row[3],
                    DateUtils.daysAgo((Integer) row[4]));
            db.insert(TABLE_TRANSACTIONS, null, toValues(t));
        }
    }

    private void createDemoAccount(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COL_FULL_NAME, "Demo User");
        values.put(COL_EMAIL, DEMO_EMAIL);
        values.put(COL_PASSWORD_HASH, SecurityUtils.hashPassword(DEMO_PASSWORD));
        values.put(COL_CREATED_AT, DateUtils.today());
        long id = db.insert(TABLE_USERS, null, values);
        if (id != -1) {
            insertSampleData(db, (int) id);
        }
    }

    // ---------------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------------

    private ContentValues toValues(Transaction t) {
        ContentValues values = new ContentValues();
        values.put(COL_USER_ID, t.getUserId());
        values.put(COL_TYPE, t.getType()); // polymorphic call: Income or Expense
        values.put(COL_AMOUNT, t.getAmount());
        values.put(COL_CATEGORY, t.getCategory());
        values.put(COL_DESCRIPTION, t.getDescription());
        values.put(COL_DATE, t.getDate());
        return values;
    }

    private ArrayList<Transaction> queryTransactions(String selection, String[] args,
                                                     String limit) {
        ArrayList<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_TRANSACTIONS, null, selection, args, null, null,
                COL_DATE + " DESC, " + COL_ID + " DESC", limit)) {
            while (c.moveToNext()) {
                list.add(TransactionFactory.create(
                        c.getString(c.getColumnIndexOrThrow(COL_TYPE)),
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getInt(c.getColumnIndexOrThrow(COL_USER_ID)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_AMOUNT)),
                        c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                        c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)),
                        c.getString(c.getColumnIndexOrThrow(COL_DATE))));
            }
        }
        return list;
    }
}
