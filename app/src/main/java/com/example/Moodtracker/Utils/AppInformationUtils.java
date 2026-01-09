package com.example.Moodtracker.Utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.widget.ImageView;


public class AppInformationUtils {
    public static Bitmap getUserPicInformation(Activity activity) {
        String string = activity.getSharedPreferences("user", 0).getString("userPic", "");
        if (string.equals("")) {
            return null;
        }
        return ImageUtils.decodeBase64(string);
    }

    public static void setRippleInformation(Activity activity, boolean z) {
        SharedPreferences.Editor edit = activity.getSharedPreferences("ripple", 0).edit();
        edit.putBoolean("clicked", z);
        edit.apply();
    }

    public static boolean getRippleInformation(Activity activity) {
        return activity.getSharedPreferences("ripple", 0).getBoolean("clicked", false);
    }

    public static void setUserPicInformation(Activity activity, ImageView imageView) {
        SharedPreferences.Editor edit = activity.getSharedPreferences("user", 0).edit();
        imageView.buildDrawingCache();
        edit.putString("userPic", ImageUtils.encodeTobase64(imageView.getDrawingCache()));
        edit.apply();
    }

    public static void setUserInformation(Activity activity, String str, String str2, String str3, String str4) {
        SharedPreferences.Editor edit = activity.getSharedPreferences("user", 0).edit();
        edit.putString("userName", str);
        edit.putString("password", str2);
        edit.putString("answer", str3);
        edit.putString("question", str4);
        edit.apply();
    }

    public static String[] getUserNameAndPasswordInformation(Activity activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("user", 0);
        return new String[]{sharedPreferences.getString("userName", ""), sharedPreferences.getString("password", "")};
    }

    public static String getUserNameInformation(Activity activity) {
        return activity.getSharedPreferences("user", 0).getString("userName", "");
    }

    public static String getPasswordInformation(Activity activity) {
        return activity.getSharedPreferences("user", 0).getString("password", "");
    }

    public static void setPasswordEnabled(boolean z, Activity activity) {
        SharedPreferences.Editor edit = activity.getSharedPreferences("user", 0).edit();
        edit.putBoolean("passwordEnabled", z);
        edit.apply();
    }

    public static boolean getPasswordEnabled(Activity activity) {
        return activity.getSharedPreferences("user", 0).getBoolean("passwordEnabled", false);
    }

    public static String[] getAnswerInformation(Activity activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("user", 0);
        return new String[]{sharedPreferences.getString("question", ""), sharedPreferences.getString("answer", "")};
    }

    public static void setRated(Context context) {
        SharedPreferences.Editor edit = context.getSharedPreferences("userActivity", 0).edit();
        edit.putBoolean("rated", true);
        edit.apply();
    }

    public static boolean isRated(Context context) {
        return context.getSharedPreferences("userActivity", 0).getBoolean("rated", false);
    }
}
