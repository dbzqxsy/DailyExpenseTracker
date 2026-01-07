package com.example.dailyexpensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "DailyExpenseTracker";
    // ★★★ 修改点1：版本号改为 5，以触发数据库更新 ★★★
    private static final int DATABASE_VERSION = 5;

    // 表名常量
    private static final String TABLE_INCOME = "Income_Details";
    private static final String TABLE_EXPENSE = "Expense_Details";
    private static final String TABLE_USER = "User_Details";
    private static final String TABLE_CATEGORY = "Categories";
    private static final String TABLE_TODO = "ToDo_List";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建分类表
        db.execSQL("CREATE TABLE " + TABLE_CATEGORY + " (CategoryId INTEGER PRIMARY KEY AUTOINCREMENT, CategoryName TEXT NOT NULL)");
        // 创建用户表
        db.execSQL("CREATE TABLE " + TABLE_USER + " (UserId INTEGER PRIMARY KEY AUTOINCREMENT, UserName TEXT NOT NULL, Email TEXT NOT NULL, ContactNo TEXT NOT NULL, Gender TEXT NOT NULL, BirthDate TEXT NOT NULL, Password TEXT NOT NULL)");
        // 创建收入表
        db.execSQL("CREATE TABLE " + TABLE_INCOME + " (IncomeId INTEGER NOT NULL, UserId INTEGER NOT NULL, Amount DOUBLE NOT NULL, CategoryName TEXT NOT NULL, Date TEXT NOT NULL, Notes TEXT, PRIMARY KEY (IncomeId, UserId), FOREIGN KEY(UserId) REFERENCES User_Details(UserId))");
        // 创建支出表
        db.execSQL("CREATE TABLE " + TABLE_EXPENSE + " (ExpenseId INTEGER NOT NULL, UserId INTEGER NOT NULL, Amount DOUBLE NOT NULL, CategoryName TEXT NOT NULL, PaymentMethod TEXT NOT NULL, Date TEXT NOT NULL, Notes TEXT, PRIMARY KEY (ExpenseId, UserId), FOREIGN KEY(UserId) REFERENCES User_Details(UserId))");

        // ★★★ 修改点2：待办事项表增加 Status 字段 (0=未完成, 1=已完成) ★★★
        db.execSQL("CREATE TABLE " + TABLE_TODO + " (TaskId INTEGER PRIMARY KEY AUTOINCREMENT, UserId INTEGER, TaskName TEXT, Date TEXT, Status INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INCOME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODO);
        onCreate(db);
    }

    // ==========================================
    //       1. 基础查询 (ViewIncome / ViewExpense)
    // ==========================================

    public Cursor getIncomes(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_INCOME + " WHERE UserId = ? ORDER BY Date DESC", new String[]{String.valueOf(userId)});
    }

    public Cursor getExpenses(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSE + " WHERE UserId = ? ORDER BY Date DESC", new String[]{String.valueOf(userId)});
    }

    public Cursor getAllTransactions(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT IncomeId as _id, Amount, CategoryName, Date, Notes, 'Income' as Type FROM " + TABLE_INCOME +
                " WHERE UserId = ?" +
                " UNION ALL " +
                "SELECT ExpenseId as _id, Amount, CategoryName, Date, Notes, 'Expense' as Type FROM " + TABLE_EXPENSE +
                " WHERE UserId = ?" +
                " ORDER BY Date DESC";
        return db.rawQuery(query, new String[]{String.valueOf(userId), String.valueOf(userId)});
    }

    // ==========================================
    //       2. 用户功能 (User)
    // ==========================================

    public void addUser(String username, String email, String contact, String gender, String birthdate, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("UserName", username);
        cv.put("Email", email);
        cv.put("ContactNo", contact);
        cv.put("Gender", gender);
        cv.put("BirthDate", birthdate);
        cv.put("Password", password);
        db.insert(TABLE_USER, null, cv);
        db.close();
    }

    public int authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USER + " WHERE Email = ? AND Password = ?", new String[]{email, password});
        int result = 0;
        if (c != null && c.moveToFirst()) result = c.getInt(0);
        if (c != null) c.close();
        db.close();
        return result;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT UserId FROM " + TABLE_USER + " WHERE Email = ?", new String[]{email});
        int userId = -1;
        if (c != null && c.moveToFirst()) userId = c.getInt(0);
        if (c != null) c.close();
        db.close();
        return userId;
    }

    // ==========================================
    //       3. 分类功能 (AddCategory)
    // ==========================================

    public void addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("CategoryName", name);
        db.insert(TABLE_CATEGORY, null, cv);
        db.close();
    }

    public ArrayList<String> getCategory() {
        ArrayList<String> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT CategoryName FROM " + TABLE_CATEGORY, null);
        while (c.moveToNext()) {
            categoryList.add(c.getString(0));
        }
        if (c != null) c.close();
        db.close();
        return categoryList;
    }

    // ==========================================
    //       4. 添加收支 (AddIncome / AddExpense)
    // ==========================================

    public boolean addIncome(int userId, double amount, String category, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT MAX(IncomeId) FROM " + TABLE_INCOME, null);
        int lastId = (c != null && c.moveToFirst()) ? c.getInt(0) + 1 : 1;
        if(c != null) c.close();

        ContentValues cv = new ContentValues();
        cv.put("IncomeId", lastId);
        cv.put("UserId", userId);
        cv.put("Amount", amount);
        cv.put("CategoryName", category);
        cv.put("Date", date);
        cv.put("Notes", notes);
        return db.insert(TABLE_INCOME, null, cv) != -1;
    }

    public boolean addExpense(int userId, double amount, String category, String payment, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT MAX(ExpenseId) FROM " + TABLE_EXPENSE, null);
        int lastId = (c != null && c.moveToFirst()) ? c.getInt(0) + 1 : 1;
        if(c != null) c.close();

        ContentValues cv = new ContentValues();
        cv.put("ExpenseId", lastId);
        cv.put("UserId", userId);
        cv.put("Amount", amount);
        cv.put("CategoryName", category);
        cv.put("PaymentMethod", payment);
        cv.put("Date", date);
        cv.put("Notes", notes);
        return db.insert(TABLE_EXPENSE, null, cv) != -1;
    }

    // ==========================================
    //       5. 报表分析 (Reports)
    // ==========================================

    public List<PieEntry> getExpenseCategoryData(int userId) {
        return new ArrayList<>();
    }

    public Cursor getTransactionCursor(int userId) {
        return getAllTransactions(userId);
    }

    public List<Transaction> getTransactionsByMonth(int userId, String yearMonth) {
        List<Transaction> transactionList = new ArrayList<>();
        Cursor cursor = getAllTransactions(userId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String amount = cursor.getString(1);
                String category = cursor.getString(2);
                String date = cursor.getString(3);
                String type = cursor.getString(5);
                boolean isExpense = "Expense".equalsIgnoreCase(type);

                String stdDate = date.replace(".", "-").replace("/", "-");
                String targetMonth = yearMonth.replace(".", "-");

                if (stdDate.startsWith(targetMonth)) {
                    transactionList.add(new Transaction(category, amount, date, isExpense));
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    public java.util.Map<String, Double> getCategorySumsByMonth(int userId, String yearMonth) {
        java.util.Map<String, Double> map = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT CategoryName, Amount, Date FROM " + TABLE_EXPENSE + " WHERE UserId = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String category = cursor.getString(0);
                    double amount = cursor.getDouble(1);
                    String dateStr = cursor.getString(2);

                    String stdDate = dateStr.replace(".", "-").replace("/", "-");
                    String targetMonth = yearMonth.replace(".", "-");

                    if (stdDate.startsWith(targetMonth)) {
                        if (map.containsKey(category)) {
                            map.put(category, map.get(category) + amount);
                        } else {
                            map.put(category, amount);
                        }
                    }
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return map;
    }

    public java.util.Map<Integer, Double> getDailySumsByMonth(int userId, String yearMonth) {
        java.util.Map<Integer, Double> map = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT Date, Amount FROM " + TABLE_EXPENSE + " WHERE UserId = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String dateStr = cursor.getString(0);
                    double amount = cursor.getDouble(1);

                    String stdDate = dateStr.replace(".", "-").replace("/", "-");
                    String targetMonth = yearMonth.replace(".", "-");

                    if (stdDate.startsWith(targetMonth)) {
                        String[] parts = stdDate.split("-");
                        if (parts.length >= 3) {
                            int day = Integer.parseInt(parts[2]);
                            if (map.containsKey(day)) {
                                map.put(day, map.get(day) + amount);
                            } else {
                                map.put(day, amount);
                            }
                        }
                    }
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return map;
    }

    // ==========================================
    //       6. 待办事项功能 (ToDo List)
    // ==========================================

    public boolean addToDo(int userId, String task, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("UserId", userId);
        cv.put("TaskName", task);
        cv.put("Date", date);
        // ★★★ 修改点3：添加任务时，默认 Status 为 0 (未完成) ★★★
        cv.put("Status", 0);
        long result = db.insert(TABLE_TODO, null, cv);
        db.close();
        return result != -1;
    }

    public Cursor getUserToDos(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TODO + " WHERE UserId = ? ORDER BY TaskId DESC", new String[]{String.valueOf(userId)});
    }

    public void deleteToDo(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TODO, "TaskId=?", new String[]{String.valueOf(taskId)});
        db.close();
    }

    // ★★★ 修改点4：新增方法，用于勾选时更新状态 ★★★
    public void updateToDoStatus(int taskId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("Status", status); // 0 或 1
        db.update(TABLE_TODO, cv, "TaskId=?", new String[]{String.valueOf(taskId)});
        db.close();
    }
}