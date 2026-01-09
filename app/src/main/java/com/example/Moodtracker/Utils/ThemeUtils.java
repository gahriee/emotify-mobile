package com.example.Moodtracker.Utils;

import android.content.Context;

import com.example.Moodtracker.R;


public class ThemeUtils {

    public static int getColorTheme(Context context) {
        return context.getSharedPreferences("theme_data", 0).getInt("theme", R.style.Theme_MyDiary);
    }
}
