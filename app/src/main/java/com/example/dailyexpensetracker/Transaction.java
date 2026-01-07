package com.example.dailyexpensetracker;

public class Transaction {
    private String category;
    private String amount;
    private String date;
    private boolean isExpense; // true代表支出，false代表收入

    // 构造函数
    public Transaction(String category, String amount, String date, boolean isExpense) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.isExpense = isExpense;
    }

    // Getter 方法
    public String getCategory() {
        return category;
    }

    public String getAmount() {
        return amount;
    }

    // ★★★ 之前报错就是因为缺少这个方法，现在补上了 ★★★
    public String getDate() {
        return date;
    }

    // 用于判断是收入还是支出，方便适配器设置颜色
    public boolean isExpense() {
        return isExpense;
    }

    // 如果之后需要修改数据，可以添加 Setter 方法，目前暂时不需要
}