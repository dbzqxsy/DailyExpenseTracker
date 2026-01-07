package com.example.dailyexpensetracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactionList;

    public TransactionAdapter(List<Transaction> transactionList) {
        this.transactionList = transactionList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 这里加载我们在 XML 步里写的 item_transaction.xml
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        // 设置文字
        holder.category.setText(transaction.getCategory());
        holder.date.setText(transaction.getDate());

        // 根据是收入还是支出，显示不同的颜色和正负号
        if (transaction.isExpense()) {
            holder.amount.setText("- " + transaction.getAmount());
            holder.amount.setTextColor(Color.parseColor("#F44336")); // 红色
            // 如果你有支出图标，可以在这里设置
            holder.icon.setImageResource(R.mipmap.add_expense);
        } else {
            holder.amount.setText("+ " + transaction.getAmount());
            holder.amount.setTextColor(Color.parseColor("#4CAF50")); // 绿色
            // 如果你有收入图标，可以在这里设置
            holder.icon.setImageResource(R.mipmap.add_income);
        }
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView category, amount, date;
        ImageView icon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // 绑定 item_transaction.xml 里的控件 ID
            category = itemView.findViewById(R.id.category);
            amount = itemView.findViewById(R.id.amount);
            date = itemView.findViewById(R.id.date);
            icon = itemView.findViewById(R.id.icon);
        }
    }
}