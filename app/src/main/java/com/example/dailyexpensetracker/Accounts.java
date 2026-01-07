package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class Accounts extends AppCompatActivity {

    // 定义控件对象
    TextView tvName, tvEmail, tvPhone, tvGender, tvDOB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accounts);

        // 1. 绑定 ID
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvGender = findViewById(R.id.tvGender);
        tvDOB = findViewById(R.id.tvDOB);

        // 2. 获取数据
        SharedPreferences sp = getSharedPreferences("spRegDetails", MODE_PRIVATE);

        tvName.setText(sp.getString("spFullName", "未设置姓名"));
        tvEmail.setText(sp.getString("spEmail", "未设置邮箱"));
        tvPhone.setText(sp.getString("spContactNo", "未设置电话"));
        tvGender.setText(sp.getString("spGender", "保密"));
        tvDOB.setText(sp.getString("spBirthdate", "未设置"));
    }

    // 3. 返回按钮点击事件
    public void loadHomepage(View view) {
        finish();
    }
}