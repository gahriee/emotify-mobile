package com.example.Moodtracker.Themes;

import android.app.Activity;
import android.content.SharedPreferences;

import com.example.Moodtracker.R;


public class ThemesHandler {
    public static final AppTheme[] themes = {
            new AppTheme(R.drawable.b0, R.drawable.b0, R.drawable.b0, R.color.floating, 0, false),
            new AppTheme(R.drawable.b1, R.drawable.b1, R.drawable.b1, R.color.floatingred, 0, false),
            new AppTheme(R.drawable.b2, R.drawable.b2, R.drawable.b2, R.color.floating, 0, false),
            new AppTheme(R.drawable.b3, R.drawable.b3, R.drawable.b3, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.b4, R.drawable.b4, R.drawable.b4, R.color.floatingblue, 0, false),
            new AppTheme(R.drawable.b5, R.drawable.b5, R.drawable.b5, R.color.floating, 0, false),
            new AppTheme(R.drawable.b6, R.drawable.b6, R.drawable.b6, R.color.floatingblue, 0, false),
            new AppTheme(R.drawable.b7, R.drawable.b7, R.drawable.b7, R.color.floatingblue, 0, false),
            new AppTheme(R.drawable.b8, R.drawable.b8, R.drawable.b8, R.color.floating, 0, false),
            new AppTheme(R.drawable.b9, R.drawable.b9, R.drawable.b9, R.color.floating, 0, false),


            new AppTheme(R.drawable.b10, R.drawable.b10, R.drawable.b10, R.color.floating, 0, false),
            new AppTheme(R.drawable.b11, R.drawable.b11, R.drawable.b11, R.color.floatingbb, 0, false),
            new AppTheme(R.drawable.b12, R.drawable.b12, R.drawable.b12, R.color.floating, 0, false),
            new AppTheme(R.drawable.b14, R.drawable.b14, R.drawable.b14, R.color.floating, 0, false),
            new AppTheme(R.drawable.b15, R.drawable.b15, R.drawable.b15, R.color.floating, 0, false),
            new AppTheme(R.drawable.b16, R.drawable.b16, R.drawable.b16, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq1, R.drawable.wq1, R.drawable.wq1, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq2, R.drawable.wq2, R.drawable.wq2, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq3, R.drawable.wq3, R.drawable.wq3, R.color.floatingbb, 0, false),
            new AppTheme(R.drawable.wq4, R.drawable.wq4, R.drawable.wq4, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq5, R.drawable.wq5, R.drawable.wq5, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq6, R.drawable.wq6, R.drawable.wq6, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq7, R.drawable.wq7, R.drawable.wq7, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq8, R.drawable.wq8, R.drawable.wq8, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq9, R.drawable.wq9, R.drawable.wq9, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq10, R.drawable.wq10, R.drawable.wq10, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq11, R.drawable.wq11, R.drawable.wq11, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq12, R.drawable.wq12, R.drawable.wq12, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq13, R.drawable.wq13, R.drawable.wq13, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq14, R.drawable.wq14, R.drawable.wq14, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq15, R.drawable.wq15, R.drawable.wq15, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq16, R.drawable.wq16, R.drawable.wq16, R.color.floating, 0, false),
            new AppTheme(R.drawable.wq17, R.drawable.wq17, R.drawable.wq17, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq18, R.drawable.wq18, R.drawable.wq18, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq19, R.drawable.wq19, R.drawable.wq19, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.wq20, R.drawable.wq20, R.drawable.wq20, R.color.floatingyellow, 0, false),
            new AppTheme(R.drawable.b17, R.drawable.b17, R.drawable.b17, R.color.floatingmendi, 0, false),
            new AppTheme(R.drawable.b13, R.drawable.b13, R.drawable.b13, R.color.floatingyellow, 0, false)};


    public void setAppTheme(AppTheme appTheme, Activity activity) {
        int i = 0;
        while (true) {
            AppTheme[] appThemeArr = themes;
            if (i >= appThemeArr.length) {
                i = 0;
                break;
            } else if (appThemeArr[i] == appTheme) {
                break;
            } else {
                i++;
            }
        }
        SharedPreferences.Editor edit = activity.getSharedPreferences("theme_data", 0).edit();
        edit.putInt("themeNo", i);
        edit.apply();
    }

    public AppTheme getAppTheme(Activity activity) {
        return themes[activity.getSharedPreferences("theme_data", 0).getInt("themeNo", 0)];
    }

    public int getAppThemeIndex(Activity activity) {
        return activity.getSharedPreferences("theme_data", 0).getInt("themeNo", 0);
    }
}


































































