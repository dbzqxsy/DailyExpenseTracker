//package com.example.dailyexpensetracker;
//
//import android.content.Context;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import java.io.FileOutputStream;
//import java.io.IOException;
//
//public class ToDoList extends AppCompatActivity {
//
//    private EditText taskEt;
//    private Button addTaskBtn;
//    private String filename = "list.txt";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_to_do_list);
//
//        // 绑定 ID (对应新 XML 中的 ID)
//        taskEt = findViewById(R.id.task);
//        addTaskBtn = findViewById(R.id.addTask);
//
//        addTaskBtn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                String task = taskEt.getText().toString();
//
//                // 优化逻辑：检查是否为空字符串，并去除首尾空格
//                if (task.trim().isEmpty()) {
//                    taskEt.requestFocus();
//                    taskEt.setError("任务内容不能为空"); // 提示语改成中文
//                } else {
//                    try {
//                        // 写入文件逻辑 (保持不变)
//                        FileOutputStream fos = openFileOutput(filename, Context.MODE_APPEND);
//                        String data = task + "\n";
//                        fos.write(data.getBytes());
//                        fos.flush();
//                        fos.close();
//
//                        Toast.makeText(getApplicationContext(), "已添加到待办清单！", Toast.LENGTH_SHORT).show();
//                        taskEt.setText(""); // 清空输入框
//
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                        Toast.makeText(getApplicationContext(), "保存失败", Toast.LENGTH_SHORT).show();
//                    }
//                }
//            }
//        });
//    }
//
//    // --- 关键修改 ---
//    // 响应 XML 中左上角返回按钮的 android:onClick="finish"
//    // 如果没有这个方法，点击返回图标会导致程序崩溃
//    public void finish(View view) {
//        super.finish(); // 调用系统原生的关闭页面方法
//    }
//}


package com.example.dailyexpensetracker;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ToDoList extends AppCompatActivity {

    private EditText taskEt;
    private Button addTaskBtn;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;

    private DBHelper dbHelper;
    private int userId;
    private ToDoAdapter adapter;
    private List<ToDoAdapter.ToDoItem> taskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_to_do_list);

        // 1. 绑定 UI (ID必须与XML一致)
        taskEt = findViewById(R.id.task);
        addTaskBtn = findViewById(R.id.addTask);
        progressBar = findViewById(R.id.pIncLoad);
        recyclerView = findViewById(R.id.recyclerToDo); // 这是您的列表控件

        // 2. 初始化数据库和用户
        dbHelper = new DBHelper(this);
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        if (email.isEmpty()) {
            Toast.makeText(this, "用户未登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userId = dbHelper.getUserId(email);

        // 3. 配置 RecyclerView (关键步骤！)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 4. 加载已有数据
        loadTasks();

        // 5. 点击添加
        addTaskBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String task = taskEt.getText().toString();

                if (task.trim().isEmpty()) {
                    taskEt.requestFocus();
                    taskEt.setError("任务内容不能为空");
                } else {
                    saveTaskToDB(task);
                }
            }
        });
    }

    private void saveTaskToDB(String task) {
        progressBar.setVisibility(View.VISIBLE);

        // 获取当前时间
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        // 存入数据库
        boolean isInserted = dbHelper.addToDo(userId, task, currentDate);

        progressBar.setVisibility(View.GONE);

        if (isInserted) {
            Toast.makeText(getApplicationContext(), "添加成功！", Toast.LENGTH_SHORT).show();
            taskEt.setText(""); // 清空输入框
            loadTasks(); // ★★★ 关键：添加完立刻刷新列表显示 ★★★
        } else {
            Toast.makeText(getApplicationContext(), "添加失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadTasks() {
        taskList = new ArrayList<>();
        Cursor cursor = dbHelper.getUserToDos(userId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                // 注意索引变化，因为中间可能插了列，建议用列名获取更稳妥
                // 假设顺序是 TaskId, UserId, TaskName, Date, Status
                String name = cursor.getString(cursor.getColumnIndexOrThrow("TaskName"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("Date"));
                // 获取 Status，如果没有这一列(旧数据)默认为0
                int statusIndex = cursor.getColumnIndex("Status");
                int status = (statusIndex != -1) ? cursor.getInt(statusIndex) : 0;

                taskList.add(new ToDoAdapter.ToDoItem(id, name, date, status));
            } while (cursor.moveToNext());
            cursor.close();
        }

        // ★★★ 传入 this (Context) ★★★
        adapter = new ToDoAdapter(this, taskList, id -> showDeleteDialog(id));
        recyclerView.setAdapter(adapter);
    }

    private void showDeleteDialog(int taskId) {
        new AlertDialog.Builder(this)
                .setTitle("删除任务")
                .setMessage("确定要删除这条任务吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    dbHelper.deleteToDo(taskId);
                    loadTasks(); // 删除后刷新
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    public void finish(View view) {
        super.finish();
    }
}