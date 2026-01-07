package com.example.dailyexpensetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Transactions extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private DBHelper dbHelper;
    private int userId;

    // 日期控制相关
    private TextView tvCurrentMonth;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        // 1. 初始化控件 (ID 必须与 XML 文件中的 ID 一致)
        recyclerView = findViewById(R.id.transactionList); // 对应 XML 的 id="transactionList"
        tvCurrentMonth = findViewById(R.id.txtCurrentMonth); // 对应 XML 的 id="txtCurrentMonth"

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. 初始化数据库和用户
        dbHelper = new DBHelper(this);
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        userId = dbHelper.getUserId(email);

        // 3. 初始化日期
        calendar = Calendar.getInstance();

        // 4. 加载数据
        updateDateDisplay();
    }

    // ★★★ 修复报错的关键：对应 XML 中的 android:onClick="prevMonth" ★★★
    public void prevMonth(View view) {
        calendar.add(Calendar.MONTH, -1);
        updateDateDisplay();
    }

    // ★★★ 修复报错的关键：对应 XML 中的 android:onClick="nextMonth" ★★★
    public void nextMonth(View view) {
        calendar.add(Calendar.MONTH, 1);
        updateDateDisplay();
    }

    // ★★★ 修复报错的关键：对应 XML 中的 android:onClick="goBack" ★★★
    // 之前你的 XML 里可能是 loadHomepage，这里统一改为 goBack 以关闭页面
    public void goBack(View view) {
        finish(); // 关闭当前页面，返回上一页
    }

    // 更新界面日期并刷新列表
    private void updateDateDisplay() {
        // 格式化为 "2026-01"
        String monthStr = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.getTime());

        // 更新顶部文字
        tvCurrentMonth.setText(monthStr);

        // 查询数据库
        loadTransactions(monthStr);
    }

    private void loadTransactions(String month) {
        // 使用 DBHelper 中 getTransactionsByMonth 获取指定月份的所有收支
        List<Transaction> list = dbHelper.getTransactionsByMonth(userId, month);

        if (list.isEmpty()) {
            Toast.makeText(this, "该月无交易记录", Toast.LENGTH_SHORT).show();
        }

        adapter = new TransactionAdapter(list);
        recyclerView.setAdapter(adapter);
    }
}