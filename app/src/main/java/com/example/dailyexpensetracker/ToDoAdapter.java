package com.example.dailyexpensetracker;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ToDoAdapter extends RecyclerView.Adapter<ToDoAdapter.ViewHolder> {

    private List<ToDoItem> list;
    private Context context;
    private DBHelper dbHelper; // 需要操作数据库
    private OnDeleteListener deleteListener;

    // 实体类增加 status 字段
    public static class ToDoItem {
        int id;
        String name;
        String date;
        int status; // 0:未完成, 1:已完成

        public ToDoItem(int id, String name, String date, int status) {
            this.id = id;
            this.name = name;
            this.date = date;
            this.status = status;
        }
    }

    public interface OnDeleteListener {
        void onDelete(int id);
    }

    // 构造函数传入 Context 以便初始化 DBHelper
    public ToDoAdapter(Context context, List<ToDoItem> list, OnDeleteListener listener) {
        this.context = context;
        this.list = list;
        this.deleteListener = listener;
        this.dbHelper = new DBHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ★★★ 使用我们新建的 item_todo.xml ★★★
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ToDoItem item = list.get(position);

        holder.tvName.setText(item.name);
        holder.tvDate.setText(item.date);

        // 1. 防止复用问题，先移除监听器
        holder.checkBox.setOnCheckedChangeListener(null);

        // 2. 设置选中状态
        boolean isDone = (item.status == 1);
        holder.checkBox.setChecked(isDone);
        updateStrikeThrough(holder.tvName, isDone);

        // 3. 点击方框事件
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int newStatus = isChecked ? 1 : 0;
            item.status = newStatus; // 更新内存数据
            dbHelper.updateToDoStatus(item.id, newStatus); // ★ 更新数据库
            updateStrikeThrough(holder.tvName, isChecked); // 更新UI
        });

        // 4. 长按删除
        holder.itemView.setOnLongClickListener(v -> {
            deleteListener.onDelete(item.id);
            return true;
        });
    }

    // 辅助方法：给文字加删除线
    private void updateStrikeThrough(TextView tv, boolean isDone) {
        if (isDone) {
            tv.setPaintFlags(tv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tv.setTextColor(0xFFAAAAAA); // 灰色
        } else {
            tv.setPaintFlags(tv.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            tv.setTextColor(0xFF333333); // 黑色
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView tvName, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.cbDone);
            tvName = itemView.findViewById(R.id.tvTaskName);
            tvDate = itemView.findViewById(R.id.tvTaskDate);
        }
    }
}