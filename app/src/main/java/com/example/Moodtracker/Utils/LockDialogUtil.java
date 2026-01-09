package com.example.Moodtracker.Utils;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import com.example.Moodtracker.Activities.EntryActivity;


public class LockDialogUtil {
    private final Activity context;

    public LockDialogUtil(Activity activity) {
        this.context = activity;
    }

    public void showDialog() {
        if (Build.VERSION.SDK_INT < 31) {
            Intent intent = new Intent(this.context, (Class<?>) EntryActivity.class);
            intent.putExtra("instant", true);
            this.context.startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
        }
    }
}
