package com.example.dailyexpensetracker;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AlarmSettings extends AppCompatActivity {

    private TimePicker timePicker;
    private Button setAlarmButton;
    private EditText labelEt; // 新增：备注输入框

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm_settings);

        // 1. 绑定控件
        timePicker = findViewById(R.id.timePicker);
        setAlarmButton = findViewById(R.id.btnSaveAlarm);
        labelEt = findViewById(R.id.notificationLabel); // 绑定备注框

        // 2. 设置保存按钮点击事件
        setAlarmButton.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override
            public void onClick(View view) {
                setAlarm();
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void setAlarm() {
        // 获取 TimePicker 的时间
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();

        // 设置 Calendar 对象
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // 如果设置的时间已经过了（比如现在10点，设的是8点），则设为明天的这个时间
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        long triggerTime = calendar.getTimeInMillis();

        // 准备发送给 AlarmReceiver 的意图
        Intent intent = new Intent(this, AlarmReceiver.class);

        // 传递备注信息
        if(labelEt != null) {
            String label = labelEt.getText().toString();
            intent.putExtra("label", label.isEmpty() ? "记得记账！" : label); // 如果为空给个默认值
        }

        // 创建 PendingIntent (注意 FLAG_IMMUTABLE 是 Android 12+ 必需的)
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                getApplicationContext(),
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 设置重复闹钟
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    AlarmManager.INTERVAL_DAY, // 每天重复
                    pendingIntent
            );

            // 格式化时间显示 (补零，例如 8:5 显示为 08:05)
            String timeStr = String.format("%02d:%02d", hour, minute);
            Toast.makeText(this, "每日提醒已设置: " + timeStr, Toast.LENGTH_SHORT).show();
        }
    }

    // ★★★ 关键：响应 XML 左上角返回按钮的 onClick="finish" ★★★
    public void finish(View view) {
        super.finish();
    }
}