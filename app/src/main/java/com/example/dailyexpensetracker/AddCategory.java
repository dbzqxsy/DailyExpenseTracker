package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

public class AddCategory extends AppCompatActivity {

    // 定义控件
    private EditText etCategory;
    private Button btnAdd;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        // 1. 绑定新 XML 中的 ID
        etCategory = findViewById(R.id.etCategory);      // 旧 ID: category
        btnAdd = findViewById(R.id.btnAddCategory);      // 旧 ID: addCategory
        progressBar = findViewById(R.id.progressBar);    // 新增的进度条

        // 2. 设置点击事件
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String categoryName = etCategory.getText().toString().trim();

                // 逻辑修复：检查字符串是否为空，而不是检查控件是否为null
                if (categoryName.isEmpty()) {
                    etCategory.requestFocus();
                    etCategory.setError("分类名称不能为空");
                } else {
                    try {
                        // 数据库操作
                        DBHelper dbh = new DBHelper(getApplicationContext());
                        dbh.addCategory(categoryName);

                        // 成功提示
                        Toast.makeText(AddCategory.this, "分类 \"" + categoryName + "\" 添加成功！", Toast.LENGTH_SHORT).show();

                        // 清空输入框，方便继续添加
                        etCategory.setText("");

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(AddCategory.this, "添加失败，请重试", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    // 3. 响应 XML 左上角返回按钮的 onClick="finish"
    // 如果没有这个方法，点击返回图标会闪退
    public void finish(View view) {
        super.finish();
    }
}