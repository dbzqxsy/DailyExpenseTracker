package com.example.dailyexpensetracker;

import android.content.Context;
import android.database.Cursor;
import android.os.Environment;
import android.widget.Toast;
import java.io.File;
import java.io.FileWriter;

public class ExportUtils {

    /**
     * 直接通过数据库 Cursor 导出数据
     * @param context 上下文
     * @param cursor 数据库查询返回的游标
     */
    public static void exportToCSV(Context context, Cursor cursor) {
        if (cursor == null || cursor.getCount() == 0) {
            Toast.makeText(context, "没有可导出的数据", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = "DailyExpenseReport_" + System.currentTimeMillis() + ".csv";
        File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(path, fileName);

        try {
            FileWriter writer = new FileWriter(file);

            // 1. 写入表头 (根据你数据库表的实际列名修改)
            writer.append("ID,类型,分类,金额,日期,备注\n");

            // 2. 遍历游标读取数据
            while (cursor.moveToNext()) {
                // 注意：这里的 getColumnIndex 内容必须和你 DBHelper 中的表字段名完全一致
                writer.append(cursor.getString(cursor.getColumnIndexOrThrow("id"))).append(",");
                writer.append(cursor.getString(cursor.getColumnIndexOrThrow("type"))).append(",");
                writer.append(cursor.getString(cursor.getColumnIndexOrThrow("category"))).append(",");
                writer.append(cursor.getString(cursor.getColumnIndexOrThrow("amount"))).append(",");
                writer.append(cursor.getString(cursor.getColumnIndexOrThrow("date"))).append(",");
                writer.append(cursor.getString(cursor.getColumnIndexOrThrow("note"))).append("\n");
            }

            writer.flush();
            writer.close();

            Toast.makeText(context, "导出成功！文件在: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "导出出错: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            cursor.close(); // 记得关闭游标防止内存泄漏
        }
    }
}