package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityPasswordOptionsBinding;
import demo.ads.GoogleAds;


public class PasswordOptionsActivity extends AppCompatActivity {
    ActivityPasswordOptionsBinding binding;
    private boolean showDialog = true;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityPasswordOptionsBinding inflate = ActivityPasswordOptionsBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());


        AppTheme appTheme = new ThemesHandler().getAppTheme(this);
        if (appTheme.isDark()) {

            Utils.setTint(this.binding.backArrow, R.color.white, this);
        }
        Utils.makeTransparentStatusBar(this);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        this.binding.backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                PasswordOptionsActivity.this.onBackPressed_on(view);
            }
        });
        if (!AppInformationUtils.getPasswordEnabled(this)) {
            disableChangePassword();
        }
        if (AppInformationUtils.getPasswordEnabled(this) && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            this.binding.passwordSwitch.setChecked(true);
        }
        this.binding.passwordSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                PasswordOptionsActivity.this.compoundButton_on(compoundButton, z);
            }
        });
        this.binding.changePasswordOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public  void onClick(View view) {
                PasswordOptionsActivity.this.EntryActivityof(view);
            }
        });
        if (appTheme.getBgImg() != 0) {
            this.binding.parentLayout.setBackground(getResources().getDrawable(appTheme.getBgImg()));
        } else {
            this.binding.parentLayout.setBackgroundColor(getResources().getColor(appTheme.getBgColor()));
        }
    }

    public void onBackPressed_on(View view) {
        onBackPressed();
    }

    public void compoundButton_on(CompoundButton compoundButton, boolean z) {
        if (z) {
            enableChangePassword();
        } else {
            disableChangePassword();
        }
        if (!AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            AppInformationUtils.setPasswordEnabled(z, this);
        } else {
            this.binding.passwordSwitch.setChecked(false);
            startActivityForResult(new Intent(this, (Class<?>) AddPasswordActivity.class), Utils.PASSWORD_REJECT_CODE);
        }
    }

    public void EntryActivityof(View view) {
        Intent intent = new Intent(this, (Class<?>) EntryActivity.class);
        intent.putExtra("confirm", true);
        startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
    }

    private void disableChangePassword() {
        this.binding.changePasswordOption.setEnabled(false);
        this.binding.changePasswordOption.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.transparent_color_light)));
    }

    private void enableChangePassword() {
        this.binding.changePasswordOption.setEnabled(true);
        this.binding.changePasswordOption.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white)));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        setResult(-1, new Intent());
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (this.showDialog && AppInformationUtils.getPasswordEnabled(this) && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            new LockDialogUtil(this).showDialog();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        this.showDialog = true;
    }

    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        this.showDialog = false;
    }
}
