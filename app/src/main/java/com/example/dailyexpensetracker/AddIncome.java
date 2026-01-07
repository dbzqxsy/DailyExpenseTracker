package com.example.dailyexpensetracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class AddIncome extends AppCompatActivity {

    private EditText amountEt, dateEt, notesEt;
    private Button addIncomeBtn;
    private Spinner inCategorySpin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        amountEt = findViewById(R.id.vInAmt);
        inCategorySpin = findViewById(R.id.vInCategory);
        dateEt = findViewById(R.id.vInDate);
        notesEt = findViewById(R.id.vInNotes);
        addIncomeBtn = findViewById(R.id.vAddIncome);

        dateEt.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showDatePickerDialog();
                }
            }
        });

        dateEt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        DBHelper dbh = new DBHelper(getApplicationContext());
        ArrayList<String> alCategory = dbh.getCategory();
        if(alCategory.isEmpty()) {
            alCategory.add("工资");
            alCategory.add("奖金");
            alCategory.add("其他");
        }

        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, alCategory);
        inCategorySpin.setAdapter(ad);

        addIncomeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String amount = amountEt.getText().toString();
                Object selectedItem = inCategorySpin.getSelectedItem();
                String category = (selectedItem != null) ? selectedItem.toString() : "其他";
                String date = dateEt.getText().toString();
                String notes = notesEt.getText().toString();

                if (amount.equals("")) {
                    amountEt.requestFocus();
                    amountEt.setError("请输入金额");
                } else {
                    DBHelper dbh = new DBHelper(getApplicationContext());

                    SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
                    String email = sp.getString("spEmail", "");
                    int userId = dbh.getUserId(email);

                    // --- 修改点：直接调用，不接收返回值 ---
                    dbh.addIncome(userId, Double.parseDouble(amount), category, date, notes);

                    // 默认保存成功，直接跳转
                    Toast.makeText(AddIncome.this, "收入已保存!", Toast.LENGTH_SHORT).show();

                    Intent i = new Intent(getApplicationContext(), Transactions.class);
                    startActivity(i);
                    finish();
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
                String monthStr = (month + 1) < 10 ? "0" + (month + 1) : String.valueOf(month + 1);
                String dayStr = dayOfMonth < 10 ? "0" + dayOfMonth : String.valueOf(dayOfMonth);
                String selectedDate = year + "-" + monthStr + "-" + dayStr;
                dateEt.setText(selectedDate);
            }
        }, year, month, day);

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    public void finish(View view) {
        super.finish();
    }
}