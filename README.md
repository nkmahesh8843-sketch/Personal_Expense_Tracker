# Personal Expense Tracker (Android, Java, SQLite)

College Java OOPs laboratory project. Java + XML only (no Kotlin, no Compose), SQLite via `SQLiteOpenHelper`, Material Design components, minSdk 24.

## How to build and run
1. Install the latest **Android Studio** (it bundles JDK 17 and the Android SDK).
2. Unzip the project, then **File > Open** and select the `PersonalExpenseTracker` folder.
3. Wait for **Gradle sync** to finish (needs internet the first time). If Studio offers an AGP/Gradle upgrade, accept it.
4. Create an emulator (Device Manager > Pixel, API 34) or plug in a phone with USB debugging.
5. Press **Run (green triangle)**.

Demo login (created automatically with sample data): `demo@expense.com` / `Demo@123`

## Project structure
```
app/src/main/java/com/example/expensetracker/
  activities/  BaseActivity, LoginActivity, RegisterActivity, MainActivity,
               AddTransactionActivity, HistoryActivity, AnalyticsActivity, ProfileActivity
  models/      User, Transaction (abstract), Income, Expense, FinanceSummary
  database/    DatabaseHelper
  adapters/    TransactionAdapter
  interfaces/  Displayable, Calculable, OnTransactionActionListener
  utils/       Validator, ValidationException, SecurityUtils, SessionManager,
               DateUtils, CurrencyUtils, Categories, TransactionFactory, CategoryChartView
app/src/main/res/  layout, drawable (vector icons), menu, color, values (colors, themes, styles)
```

## Screen flow
Login <-> Register -> Dashboard. Bottom navigation: Dashboard, History, Analytics, Profile.
Dashboard / History -> Add or Edit Transaction (tap a row to edit). Profile -> Logout -> Login.

## Database
`users(id, full_name, email UNIQUE, password_hash, created_at)`
`transactions(id, user_id FK, type, amount, category, description, date)`
One user has many transactions (ON DELETE CASCADE). Passwords are stored as SHA-256 hashes.

CRUD methods in `DatabaseHelper`:
| | Users | Transactions |
|---|---|---|
| Create | `addUser` | `addTransaction` |
| Read | `loginUser`, `getUserById`, `emailExists` | `getTransactions`, `getRecentTransactions`, `getTransactionById`, `getTotal`, `getCategoryTotals` |
| Update | `updateUser` | `updateTransaction` |
| Delete | `deleteUser` | `deleteTransaction` |

## Features checklist
- Register / Login with validation (email format, password strength, confirm password)
- Dashboard: balance, income, expenses, 5 recent transactions
- Add / edit transaction: type toggle, amount, category dropdown, description, date picker
- History: All / Income / Expense tabs, category filter, delete with confirmation
- Analytics: month switcher, monthly income, expenses, remaining balance, spend-ratio bar, category bar chart (custom `CategoryChartView`)
- Profile: user info, edit name, add sample data, logout, delete account

## The four OOP pillars (where to find them)

**1. Encapsulation** - `models/User.java`, `models/Transaction.java`: every field is `private`, accessed through public getters/setters (`getAmount()`, `setAmount()`, `getCategory()` ...). `FinanceSummary` keeps its totals private and exposes read-only getters.

**2. Inheritance** - `Transaction` (base class) -> `Income` and `Expense` (`extends Transaction`). They reuse the fields, getters and `getTitle()/getSubtitle()` from the parent and call `super(...)` in constructors. `LoginActivity`, `MainActivity` etc. all extend `BaseActivity`, which extends `AppCompatActivity`.

**3. Polymorphism**
- Method overriding: `Income` and `Expense` override `getType()`, `getSignedAmount()`, `getDisplayAmount()`, `getColorRes()`, `getIconRes()` differently (`+` green vs `-` red).
- Runtime polymorphism: `TransactionFactory.create(...)` returns a `Transaction` reference; `TransactionAdapter.onBindViewHolder`, `FinanceSummary.add` and `DatabaseHelper.toValues` call the methods without knowing if the object is Income or Expense.
- Method overloading: `DatabaseHelper.getTransactions(userId)` / `getTransactions(userId, type, category)`; `getTotal(userId, type)` / `getTotal(userId, type, monthKey)`; `insertSampleData(int)` / `insertSampleData(db, int)`; `CurrencyUtils.format(amount)` / `format(amount, showDecimals)`; `DateUtils.toStorage(Calendar)` / `toStorage(y, m, d)`; `Validator.validateNotEmpty(v)` / `validateNotEmpty(v, field)`; constructors in `User`, `Transaction`, `FinanceSummary`, `TransactionAdapter`.

**4. Abstraction**
- Abstract class: `Transaction` (cannot be instantiated; declares abstract `getType()`), `BaseActivity` (abstract `getLayoutId()`, `initViews()`).
- Interfaces: `Displayable` and `Calculable` (implemented by `Transaction`), `OnTransactionActionListener` (implemented by `HistoryActivity` and an anonymous class in `MainActivity`).

**Other required concepts**
- Collections: `ArrayList<Transaction>` everywhere, `LinkedHashMap<String, Double>` for category totals, `LinkedHashSet` in `Categories.all()`.
- Exception handling: custom checked `ValidationException`; `NumberFormatException`, `SQLiteException`, `ParseException`, `NoSuchAlgorithmException` are caught where they can occur.
- Constructors and constructor chaining: `this(...)` and `super(...)` in `User`, `Transaction`, `Income`, `Expense`.

## Test checklist
1. Login with the demo account; dashboard shows balance and 5 recent items.
2. Register a new user; dashboard is empty with a "Load sample data" button.
3. Add an expense and an income; check dashboard totals change.
4. History: switch All/Income/Expense, filter by category, tap a row to edit, delete one.
5. Analytics: switch months with the arrows; chart and totals follow.
6. Profile: edit name, logout, log back in.
