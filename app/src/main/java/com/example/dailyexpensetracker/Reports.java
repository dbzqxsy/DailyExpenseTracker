package com.example.dailyexpensetracker;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class Reports extends AppCompatActivity {

    private TextView tvTitle, tvNoData, tvFooter, tvCurrentMonth;
    private PieChart pieChart;
    private BarChart barChart;
    private RecyclerView recyclerView;

    private DBHelper dbHelper;
    private int userId;
    private Calendar calendar; // 用于管理当前选择的月份
    private String currentType = "pie"; // 记录当前图表类型

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        tvTitle = findViewById(R.id.tvReportTitle);
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth); // 新增的月份显示控件
        tvNoData = findViewById(R.id.tvNoData);
        tvFooter = findViewById(R.id.tvFooterNote);
        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        recyclerView = findViewById(R.id.reportRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        if (email.isEmpty()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userId = dbHelper.getUserId(email);

        // 1. 初始化日历为当前时间
        calendar = Calendar.getInstance();

        // 2. 获取跳转进来的类型
        String type = getIntent().getStringExtra("report_type");
        if (type != null) {
            currentType = type;
        }

        // 3. 初始化界面显示
        updateDateDisplay();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 每次回到页面刷新一次数据
        updateDateDisplay();
    }

    // ★★★ 核心：日期切换逻辑 ★★★

    // 点击“上个月” (XML onClick绑定)
    public void prevMonth(View view) {
        calendar.add(Calendar.MONTH, -1);
        updateDateDisplay();
    }

    // 点击“下个月” (XML onClick绑定)
    public void nextMonth(View view) {
        calendar.add(Calendar.MONTH, 1);
        updateDateDisplay();
    }

    // 更新界面日期并刷新数据
    private void updateDateDisplay() {
        // 格式化为 "2026-01" 这种格式，DBHelper 需要用这个格式去查询
        String monthStr = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.getTime());

        // 更新界面中间的文字
        tvCurrentMonth.setText(monthStr);

        // 刷新图表
        handleReportType(currentType, monthStr);
    }

    private void handleReportType(String type, String month) {
        pieChart.setVisibility(View.GONE);
        barChart.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        tvNoData.setVisibility(View.GONE);

        switch (type) {
            case "pie":
                setupPieChart(month);
                break;
            case "bar":
                setupBarChart(month);
                break;
            case "monthly":
                setupMonthlyList(month);
                break;
            case "yearly":
                tvTitle.setText("年度报表");
                tvNoData.setText("年度分析功能开发中...");
                tvNoData.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void setupPieChart(String month) {
        tvTitle.setText("支出分类占比");
        pieChart.setVisibility(View.VISIBLE);
        tvFooter.setText("* 统计范围：所选月份支出分类");

        Map<String, Double> dataMap = dbHelper.getCategorySumsByMonth(userId, month);

        if (dataMap.isEmpty()) {
            pieChart.setVisibility(View.GONE);
            tvNoData.setVisibility(View.VISIBLE);
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : dataMap.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(14f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("支出\n分布");
        pieChart.animateY(500); // 切换时动画稍微快一点
        pieChart.invalidate();
    }

    private void setupBarChart(String month) {
        tvTitle.setText("每日支出趋势");
        barChart.setVisibility(View.VISIBLE);
        tvFooter.setText("* 统计范围：所选月份每日支出");

        Map<Integer, Double> dataMap = dbHelper.getDailySumsByMonth(userId, month);

        if (dataMap.isEmpty()) {
            barChart.setVisibility(View.GONE);
            tvNoData.setVisibility(View.VISIBLE);
            return;
        }

        Map<Integer, Double> sortedMap = new TreeMap<>(dataMap);
        List<BarEntry> entries = new ArrayList<>();

        for (Map.Entry<Integer, Double> entry : sortedMap.entrySet()) {
            entries.add(new BarEntry(entry.getKey(), entry.getValue().floatValue()));
        }

        BarDataSet set = new BarDataSet(entries, "每日支出");
        set.setColors(ColorTemplate.VORDIPLOM_COLORS);
        set.setValueTextSize(12f);

        BarData barData = new BarData(set);
        barData.setBarWidth(0.6f);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.setFitBars(true);
        barChart.animateY(500);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.invalidate();
    }

    private void setupMonthlyList(String month) {
        tvTitle.setText("收支明细表");
        recyclerView.setVisibility(View.VISIBLE);
        tvFooter.setText("* 包含所选月份所有的收入和支出");

        List<Transaction> reportList = dbHelper.getTransactionsByMonth(userId, month);

        if (reportList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvNoData.setVisibility(View.VISIBLE);
            return;
        }

        TransactionAdapter adapter = new TransactionAdapter(reportList);
        recyclerView.setAdapter(adapter);
    }

    public void finish(View view) {
        super.finish();
    }
}