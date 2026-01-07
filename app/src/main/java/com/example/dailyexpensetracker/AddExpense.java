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

public class AddExpense extends AppCompatActivity {

    private EditText amountEt, dateEt, notesEt;
    private Button addExpenseBtn;
    private Spinner exCategorySpin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        amountEt = findViewById(R.id.vExpAmt);
        exCategorySpin = findViewById(R.id.vExpCategory);
        dateEt = findViewById(R.id.vExpDate);
        notesEt = findViewById(R.id.vExpNotes);
        addExpenseBtn = findViewById(R.id.vAddExpense);

        DBHelper dbh = new DBHelper(getApplicationContext());
        ArrayList<String> alCategory = dbh.getCategory();
        if(alCategory.isEmpty()) {
            alCategory.add("餐饮");
            alCategory.add("交通");
            alCategory.add("购物");
        }

        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, alCategory);
        exCategorySpin.setAdapter(ad);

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

        addExpenseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String amount = amountEt.getText().toString();
                Object selectedItem = exCategorySpin.getSelectedItem();
                String category = (selectedItem != null) ? selectedItem.toString() : "其他";
                String payment = "默认";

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
                    dbh.addExpense(userId, Double.parseDouble(amount), category, payment, date, notes);

                    // 默认保存成功，直接跳转
                    Toast.makeText(AddExpense.this, "支出已保存!", Toast.LENGTH_SHORT).show();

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