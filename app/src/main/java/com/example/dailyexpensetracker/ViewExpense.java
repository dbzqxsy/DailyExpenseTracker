package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;

import java.util.ArrayList;

public class ViewExpense extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private ArrayList<Transaction> transactionList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 注意：这里需要确认你的 XML 布局文件名是 activity_view_expense
        setContentView(R.layout.activity_view_expense);

        // 注意：这里需要确认 XML 里的 ID，有可能是 recyclerViewExpense
        // 如果这里闪退，请把下面的 R.id.recyclerView 改成你在 xml 里的 id
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);
        transactionList = new ArrayList<>();

        loadData();
    }

    private void loadData() {
        transactionList.clear();

        // 1. 获取 UserID
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        int userId = dbHelper.getUserId(email);

        // 2. ★★★ 修复点：这里必须传入 userId ★★★
        Cursor cursor = dbHelper.getExpenses(userId);

        if (cursor != null) {
            int amountIdx = cursor.getColumnIndex("Amount");
            int categoryIdx = cursor.getColumnIndex("CategoryName");
            int dateIdx = cursor.getColumnIndex("Date");

            if (amountIdx != -1 && categoryIdx != -1 && dateIdx != -1) {
                while (cursor.moveToNext()) {
                    String amount = cursor.getString(amountIdx);
                    String category = cursor.getString(categoryIdx);
                    String date = cursor.getString(dateIdx);

                    // true 表示支出
                    transactionList.add(new Transaction(category, amount, date, true));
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