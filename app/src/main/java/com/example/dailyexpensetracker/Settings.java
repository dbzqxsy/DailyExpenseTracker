package com.example.dailyexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.view.View; // 必须导入 View

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class Settings extends PreferenceActivity {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 绑定修改后的布局 (activity_settings.xml)
        // 这一步非常重要，否则你的极简白背景和顶部栏不会显示
        setContentView(R.layout.activity_settings);

        // 2. 加载设置项 (res/xml/settings.xml)
        // 这些是具体的开关列表
        addPreferencesFromResource(R.xml.settings);

        // --- 下面是具体的设置逻辑 (保持不变) ---

        // 闹钟设置
        Preference alarmPreference = findPreference("prefAlarmSound");
        if (alarmPreference != null) {
            alarmPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    Intent intent = new Intent(getApplicationContext(), AlarmSettings.class);
                    startActivity(intent);
                    return true;
                }
            });
        }

        ListPreference languagePreference = (ListPreference) findPreference("prefLang");
        ListPreference fontStylePreference = (ListPreference) findPreference("prefFontStyle");
        ListPreference fontSizePreference = (ListPreference) findPreference("prefFontSize");

        // 语言设置
        if (languagePreference != null) {
            languagePreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    String languageCode = newValue.toString();
                    savePreference("prefLang", languageCode);

                    if (languageCode.equals("zh")) {
                        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags("zh-CN");
                        AppCompatDelegate.setApplicationLocales(appLocale);
                    } else {
                        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags("en");
                        AppCompatDelegate.setApplicationLocales(appLocale);
                    }
                    return true;
                }
            });
        }

        // 字体样式
        if (fontStylePreference != null) {
            fontStylePreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    savePreference("prefFontStyle", newValue.toString());
                    return true;
                }
            });
        }

        // 字体大小
        if (fontSizePreference != null) {
            fontSizePreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    savePreference("prefFontSize", newValue.toString());
                    return true;
                }
            });
        }
    }

    // --- 【关键修改】 ---
    // 响应 XML 左上角返回图标的 android:onClick="finish"
    // 以前是 loadHomepage，现在改成 finish 以匹配新 UI
    public void finish(View view) {
        super.finish(); // 关闭当前页面，返回上一页
    }

    // 保存偏好设置的辅助方法
    private void savePreference(String key, String value) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(key, value);
        editor.apply();
    }
}