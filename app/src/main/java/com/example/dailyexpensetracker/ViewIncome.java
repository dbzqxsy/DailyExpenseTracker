package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;

import java.util.ArrayList;

public class ViewIncome extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private ArrayList<Transaction> transactionList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_income);

        // 如果报错，请确认 XML 里是 recyclerView 还是 transactionList
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);
        transactionList = new ArrayList<>();

        loadData();
    }

    private void loadData() {
        transactionList.clear();

        // 1. 先从 SP 获取邮箱，再查 UserID (这是最稳妥的)
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        int userId = dbHelper.getUserId(email);

        // 2. 调用带参数的查询方法 (传入 userId)
        Cursor cursor = dbHelper.getIncomes(userId);

        if (cursor != null) {
            // 根据列名获取索引，更安全
            int amountIdx = cursor.getColumnIndex("Amount");
            int categoryIdx = cursor.getColumnIndex("CategoryName");
            int dateIdx = cursor.getColumnIndex("Date");

            // 如果索引有效
            if (amountIdx != -1 && categoryIdx != -1 && dateIdx != -1) {
                while (cursor.moveToNext()) {
                    String amount = cursor.getString(amountIdx);
                    String category = cursor.getString(categoryIdx);
                    String date = cursor.getString(dateIdx);

                    // false 表示收入
                    transactionList.add(new Transaction(category, amount, date, false));
                }
            }
            cursor.close();
        }

        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);
    }

    public void finish(View view) {
        super.finish();
    }
}