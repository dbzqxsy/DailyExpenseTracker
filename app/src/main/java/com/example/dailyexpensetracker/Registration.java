package com.example.dailyexpensetracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class Registration extends AppCompatActivity {

    private EditText fullNameEt, emailEt, contactNoEt, birthdateEt, passEt, conPassEt;
    private RadioGroup genderRg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        // 1. 初始化控件 (在 onCreate 中只做一次)
        fullNameEt = findViewById(R.id.fullName);
        emailEt = findViewById(R.id.email);
        contactNoEt = findViewById(R.id.contactNo);
        genderRg = findViewById(R.id.gender);
        birthdateEt = findViewById(R.id.birthdate);
        passEt = findViewById(R.id.pass);
        conPassEt = findViewById(R.id.conPass);

        // 2. 设置日期选择器监听
        // 点击输入框或者焦点变化时弹出
        birthdateEt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        birthdateEt.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showDatePickerDialog();
                }
            }
        });
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                // 格式化日期：加上前导0
                String monthStr = (month + 1) < 10 ? "0" + (month + 1) : String.valueOf(month + 1);
                String dayStr = dayOfMonth < 10 ? "0" + dayOfMonth : String.valueOf(dayOfMonth);
                String selectedDate = year + "-" + monthStr + "-" + dayStr;
                birthdateEt.setText(selectedDate);
            }
        }, year, month, day);

        // 设置最大日期为10年前 (限制最小年龄)
        Calendar maxDateCalendar = Calendar.getInstance();
        maxDateCalendar.add(Calendar.YEAR, -10);
        datePickerDialog.getDatePicker().setMaxDate(maxDateCalendar.getTimeInMillis());

        datePickerDialog.show();
    }

    public void loadLoginPage(View view) {
        Intent i = new Intent(Registration.this, Login.class);
        startActivity(i);
        finish(); // 关闭注册页
    }

    public void register(View view) {
        // 获取输入内容
        String fullName = fullNameEt.getText().toString().trim();
        String email = emailEt.getText().toString().trim();
        String contactNo = contactNoEt.getText().toString().trim();
        String birthdate = birthdateEt.getText().toString().trim();
        String pass = passEt.getText().toString().trim();
        String conPass = conPassEt.getText().toString().trim();

        // 获取性别
        int selectedGenderId = genderRg.getCheckedRadioButtonId();
        String genderStr = "";
        if (selectedGenderId != -1) {
            RadioButton selectedRb = findViewById(selectedGenderId);
            genderStr = selectedRb.getText().toString();
        }

        // 执行验证
        if (validate(fullName, email, contactNo, selectedGenderId, birthdate, pass, conPass)) {

            // 保存到数据库
            DBHelper dbh = new DBHelper(getApplicationContext());
            try {
                // 检查邮箱是否已存在 (可选优化)
                // ...

                dbh.addUser(fullName, email, contactNo, genderStr, birthdate, pass);

                // 保存简单的注册信息到 SP (可选，通常登录后才存 SP)
                SharedPreferences pref = getSharedPreferences("spRegDetails", MODE_PRIVATE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putString("spFullName", fullName);
                editor.putString("spEmail", email);
                editor.apply();

                Toast.makeText(getApplicationContext(), "注册成功！请登录", Toast.LENGTH_SHORT).show();

                // 跳转到登录页
                Intent i = new Intent(getApplicationContext(), Login.class);
                startActivity(i);
                finish();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "注册失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 验证逻辑：返回 boolean
    private boolean validate(String fullName, String email, String contactNo, int genderId, String birthdate, String pass, String conPass) {

        if (fullName.isEmpty()) {
            fullNameEt.setError("请输入全名");
            fullNameEt.requestFocus();
            return false;
        } else if (!fullName.matches("^[\\u4e00-\\u9fa5A-Za-z ]+$")) { // 支持中文和英文名
            fullNameEt.setError("姓名只能包含字母或汉字");
            fullNameEt.requestFocus();
            return false;
        }

        if (email.isEmpty()) {
            emailEt.setError("请输入邮箱");
            emailEt.requestFocus();
            return false;
        } else if (!email.matches("^[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+$")) { // 通用邮箱正则
            emailEt.setError("邮箱格式不正确");
            emailEt.requestFocus();
            return false;
        }

        if (contactNo.isEmpty()) {
            contactNoEt.setError("请输入手机号");
            contactNoEt.requestFocus();
            return false;
        } else if (!contactNo.matches("^1[3-9]\\d{9}$")) { // 中国大陆手机号正则
            contactNoEt.setError("请输入有效的11位手机号码");
            contactNoEt.requestFocus();
            return false;
        }

        if (genderId == -1) {
            Toast.makeText(getApplicationContext(), "请选择性别", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (birthdate.isEmpty()) {
            birthdateEt.setError("请选择生日");
            // birthdateEt.requestFocus(); // 只有点击才弹出，focus有时候会怪怪的
            return false;
        }

        if (pass.isEmpty()) {
            passEt.setError("请输入密码");
            passEt.requestFocus();
            return false;
        } else if (pass.length() < 6) { // 稍微放宽一点限制
            passEt.setError("密码长度至少6位");
            passEt.requestFocus();
            return false;
        }

        if (conPass.isEmpty()) {
            conPassEt.setError("请确认密码");
            conPassEt.requestFocus();
            return false;
        } else if (!conPass.equals(pass)) {
            conPassEt.setError("两次输入的密码不一致");
            conPassEt.requestFocus();
            return false;
        }

        return true;
    }

    // 响应 XML 左上角返回图标
    public void finish(View view) {
        super.finish();
    }
}