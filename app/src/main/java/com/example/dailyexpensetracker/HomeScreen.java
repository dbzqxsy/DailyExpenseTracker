//package com.example.dailyexpensetracker;
//
//import android.content.DialogInterface;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.database.Cursor;
//import android.os.Bundle;
//import android.view.Menu;
//import android.view.MenuItem;
//import android.view.View;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class HomeScreen extends AppCompatActivity {
//
//    private RecyclerView recyclerView;
//    private TransactionAdapter adapter;
//    private List<Transaction> transactionList;
//
//    // 对应 XML 中的三个统计文本框
//    private TextView tvTotalBalance, tvMonthlyIncome, tvMonthlyExpense;
//    private DBHelper dbh;
//    private int userId;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_home_screen);
//
//        // 1. 初始化数据库工具
//        dbh = new DBHelper(this);
//
//        // ★★★ 修改点 1：统一使用邮箱获取 ID，确保数据加载更稳定 ★★★
//        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
//        String email = sp.getString("spEmail", "");
//        userId = dbh.getUserId(email);
//        // (之前是用 getInt 可能导致获取不到，改为和其他页面一样的逻辑)
//
//        // 2. 绑定 XML 控件 ID
//        tvTotalBalance = findViewById(R.id.tvTotalBalance);
//        tvMonthlyIncome = findViewById(R.id.tvMonthlyIncome);
//        tvMonthlyExpense = findViewById(R.id.tvMonthlyExpense);
//        recyclerView = findViewById(R.id.dashboardRecycler);
//
//        // 3. 配置 RecyclerView
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//        recyclerView.setHasFixedSize(true);
//        recyclerView.setNestedScrollingEnabled(false); // 配合 NestedScrollView 使用
//    }
//
//    // 每次回到主页（例如添加完账单回来）都会自动刷新
//    @Override
//    protected void onResume() {
//        super.onResume();
//        refreshData();
//    }
//
//    private void refreshData() {
//        loadTransactionsFromDB(); // 先从数据库读取列表
//        updateTopSummary();       // 根据列表计算并更新顶部金额
//    }
//
//    // 核心统计逻辑：遍历当前列表计算总额
//    private void updateTopSummary() {
//        double totalIncome = 0;
//        double totalExpense = 0;
//
//        // 防止空指针
//        if (transactionList == null) return;
//
//        for (Transaction t : transactionList) {
//            try {
//                double val = Double.parseDouble(t.getAmount());
//                if (!t.isExpense()) {
//                    totalIncome += val; // 收入
//                } else {
//                    totalExpense += val; // 支出
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//        double balance = totalIncome - totalExpense;
//
//        // 更新 UI 界面数值
//        tvMonthlyIncome.setText("+ " + String.format("%.2f", totalIncome));
//        tvMonthlyExpense.setText("- " + String.format("%.2f", totalExpense));
//        tvTotalBalance.setText(String.format("%.2f", balance));
//    }
//
//    private void loadTransactionsFromDB() {
//        transactionList = new ArrayList<>();
//        // 从数据库获取该用户的全部交易记录
//        Cursor cursor = dbh.getAllTransactions(userId);
//
//        if (cursor != null && cursor.moveToFirst()) {
//            do {
//                // 根据你 DBHelper 中 query 的列索引取值
//                String amount = cursor.getString(1);
//                String category = cursor.getString(2);
//                String date = cursor.getString(3);
//                String type = cursor.getString(5); // 'Income' 或 'Expense'
//
//                boolean isExpense = type.equalsIgnoreCase("Expense");
//                transactionList.add(new Transaction(category, amount, date, isExpense));
//            } while (cursor.moveToNext());
//            cursor.close();
//        }
//
//        adapter = new TransactionAdapter(transactionList);
//        recyclerView.setAdapter(adapter);
//    }
//
//    // --- XML 顶部及中部按钮跳转逻辑 ---
//
//    public void loadAddIncome(View v) {
//        startActivity(new Intent(this, AddIncome.class));
//    }
//
//    public void loadAddExpense(View v) {
//        startActivity(new Intent(this, AddExpense.class));
//    }
//
//    public void loadTransactions(View v) {
//        startActivity(new Intent(this, Transactions.class));
//    }
//
//    // --- ★★★ 修改点 2：数据中心四个卡片的跳转逻辑 (带上 report_type) ★★★ ---
//
//    public void loadMonthlyReport(View v) {
//        Intent intent = new Intent(this, Reports.class);
//        intent.putExtra("report_type", "monthly"); // 告诉 Reports 页面：我要看月报列表
//        startActivity(intent);
//    }
//
//    public void loadYearlyReport(View v) {
//        Intent intent = new Intent(this, Reports.class);
//        intent.putExtra("report_type", "yearly"); // 告诉 Reports 页面：我要看年报
//        startActivity(intent);
//    }
//
//    public void loadBarChart(View v) {
//        Intent intent = new Intent(this, Reports.class);
//        intent.putExtra("report_type", "bar"); // 告诉 Reports 页面：我要看柱状图
//        startActivity(intent);
//    }
//
//    public void loadPieChart(View v) {
//        Intent intent = new Intent(this, Reports.class);
//        intent.putExtra("report_type", "pie"); // 告诉 Reports 页面：我要看饼状图
//        startActivity(intent);
//    }
//
//    // --- 顶部菜单 Overflow Menu 逻辑 ---
//
//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        getMenuInflater().inflate(R.menu.home_screen_menu, menu);
//        return true;
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
//        int id = item.getItemId();
//        if (id == R.id.viewIncome) {
//            startActivity(new Intent(this, ViewIncome.class));
//            return true;
//        } else if (id == R.id.viewExpense) {
//            startActivity(new Intent(this, ViewExpense.class));
//            return true;
//        } else if (id == R.id.addCategoryMenu) {
//            startActivity(new Intent(this, AddCategory.class));
//            return true;
//        } else if (id == R.id.toDoList) {
//            startActivity(new Intent(this, ToDoList.class));
//            return true;
//        } else if (id == R.id.settings) {
//            startActivity(new Intent(this, Settings.class));
//            return true;
//        } else if (id == R.id.logout) {
//            showLogoutDialog();
//            return true;
//        }
//        return super.onOptionsItemSelected(item);
//    }
//
//    private void showLogoutDialog() {
//        new AlertDialog.Builder(this)
//                .setTitle("退出登录")
//                .setMessage("确定要退出应用吗？")
//                .setCancelable(false)
//                .setPositiveButton("是", (dialog, i) -> {
//                    // 清除任务栈返回登录页
//                    Intent intent = new Intent(HomeScreen.this, Login.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                    startActivity(intent);
//                    finish();
//                })
//                .setNegativeButton("否", (dialog, i) -> dialog.dismiss())
//                .show();
//    }
//
//    // 添加在 HomeScreen.java 的最后面
//
//    public void loadAccounts(View view) {
//        // 假设你的用户信息页面是 Accounts.class
//        startActivity(new Intent(this, Accounts.class));
//    }
//
//    public void loadAboutUs(View view) {
//        // 假设你的关于我们页面是 AboutUs.class
//        startActivity(new Intent(this, AboutUs.class));
//    }
//}

package com.example.dailyexpensetracker;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeScreen extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;

    // 对应 XML 中的三个统计文本框
    private TextView tvTotalBalance, tvMonthlyIncome, tvMonthlyExpense;
    private DBHelper dbh;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);

        // 1. 初始化数据库工具
        dbh = new DBHelper(this);

        // 获取用户ID
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        userId = dbh.getUserId(email);

        // 2. 绑定 XML 控件 ID
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvMonthlyIncome = findViewById(R.id.tvMonthlyIncome);
        tvMonthlyExpense = findViewById(R.id.tvMonthlyExpense);
        recyclerView = findViewById(R.id.dashboardRecycler);

        // 3. 配置 RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        loadTransactionsFromDB(); // 读取所有列表
        updateTopSummary();       // 计算本月总额
    }

    // ★★★ 核心修改：只统计【本月】的收支情况 ★★★
    private void updateTopSummary() {
        double totalIncome = 0;
        double totalExpense = 0;

        if (transactionList == null) return;

        // 1. 获取当前月份字符串 (格式: "2026-01")
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        for (Transaction t : transactionList) {
            try {
                // 2. 格式化交易日期 (把数据库可能的 2026.01.05 统一变成 2026-01-05)
                String tDate = t.getDate().replace(".", "-").replace("/", "-");

                // 3. 只有当日期是以 "2026-01" 开头时，才算进顶部的总账
                if (tDate.startsWith(currentMonth)) {
                    double val = Double.parseDouble(t.getAmount());
                    if (!t.isExpense()) {
                        totalIncome += val; // 收入
                    } else {
                        totalExpense += val; // 支出
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        double balance = totalIncome - totalExpense;

        // 更新 UI 界面数值
        tvMonthlyIncome.setText("+ " + String.format("%.2f", totalIncome));
        tvMonthlyExpense.setText("- " + String.format("%.2f", totalExpense));
        tvTotalBalance.setText(String.format("%.2f", balance));
    }

    private void loadTransactionsFromDB() {
        transactionList = new ArrayList<>();
        // 从数据库获取该用户的全部交易记录 (列表依然显示全部历史，方便查看)
        Cursor cursor = dbh.getAllTransactions(userId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String amount = cursor.getString(1);
                String category = cursor.getString(2);
                String date = cursor.getString(3);
                String type = cursor.getString(5);

                boolean isExpense = type.equalsIgnoreCase("Expense");
                transactionList.add(new Transaction(category, amount, date, isExpense));
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);
    }

    // --- 跳转逻辑 ---

    public void loadAddIncome(View v) {
        startActivity(new Intent(this, AddIncome.class));
    }

    public void loadAddExpense(View v) {
        startActivity(new Intent(this, AddExpense.class));
    }

    public void loadTransactions(View v) {
        startActivity(new Intent(this, Transactions.class));
    }

    public void loadMonthlyReport(View v) {
        Intent intent = new Intent(this, Reports.class);
        intent.putExtra("report_type", "monthly");
        startActivity(intent);
    }

    public void loadYearlyReport(View v) {
        Intent intent = new Intent(this, Reports.class);
        intent.putExtra("report_type", "yearly");
        startActivity(intent);
    }

    public void loadBarChart(View v) {
        Intent intent = new Intent(this, Reports.class);
        intent.putExtra("report_type", "bar");
        startActivity(intent);
    }

    public void loadPieChart(View v) {
        Intent intent = new Intent(this, Reports.class);
        intent.putExtra("report_type", "pie");
        startActivity(intent);
    }

    // --- 菜单和用户信息跳转 ---

    public void loadAccounts(View view) {
        startActivity(new Intent(this, Accounts.class));
    }

    public void loadAboutUs(View view) {
        startActivity(new Intent(this, AboutUs.class));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_screen_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.viewIncome) {
            startActivity(new Intent(this, ViewIncome.class));
            return true;
        } else if (id == R.id.viewExpense) {
            startActivity(new Intent(this, ViewExpense.class));
            return true;
        } else if (id == R.id.addCategoryMenu) {
            startActivity(new Intent(this, AddCategory.class));
            return true;
        } else if (id == R.id.toDoList) {
            startActivity(new Intent(this, ToDoList.class));
            return true;
        } else if (id == R.id.settings) {
            startActivity(new Intent(this, Settings.class));
            return true;
        } else if (id == R.id.logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("退出登录")
                .setMessage("确定要退出应用吗？")
                .setCancelable(false)
                .setPositiveButton("是", (dialog, i) -> {
                    Intent intent = new Intent(HomeScreen.this, Login.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("否", (dialog, i) -> dialog.dismiss())
                .show();
    }
}