package com.example.Moodtracker.Activities;


import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SpinnerAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;



import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.databinding.ActivityPasswordQuestionsBinding;

import demo.ads.GoogleAds;


public class PasswordQuestionsActivity extends AppCompatActivity {
    ActivityPasswordQuestionsBinding binding;
    boolean edit = false;
    String key;
    private String[] questionSpinnerString;

    @SuppressLint("WrongConstant")
    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityPasswordQuestionsBinding inflate = ActivityPasswordQuestionsBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());


        this.questionSpinnerString = getResources().getStringArray(R.array.questionMenus);
        this.key = getIntent().getStringExtra("key");
        this.edit = getIntent().getBooleanExtra("edit", false);
        getWindow().setFlags(512, 512);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setQuestionsSpinner();
        setUpTheme();
        if (!this.edit) {
            this.binding.saveBtn.setText(R.string.ok);
            this.binding.questionTv.setText(AppInformationUtils.getAnswerInformation(this)[0]);
            this.binding.questionTv.setVisibility(0);
            this.binding.questionsSpinner.setVisibility(View.GONE);
            this.binding.spinnerCardView.setVisibility(View.GONE);
        }
        this.binding.saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                PasswordQuestionsActivity.this.ansInps(view);
            }
        });
    }

    @SuppressLint({"WrongConstant", "ShowToast"})
    public void ansInps(View view) {
        if (this.edit) {
            if (this.binding.ansInp.getText().toString().isEmpty()) {
                Toast.makeText(this, getResources().getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
                return;
            }
            AppInformationUtils.setUserInformation(this, AppInformationUtils.getUserNameInformation(this), this.key, this.binding.ansInp.getText().toString(), this.questionSpinnerString[this.binding.questionsSpinner.getSelectedItemPosition()]);
            AppInformationUtils.setPasswordEnabled(true, this);
            startActivity(new Intent(this, (Class<?>) EntryActivity.class));
            finishAffinity();
            return;
        }
        if (this.binding.ansInp.getText().toString().equals(AppInformationUtils.getAnswerInformation(this)[1])) {
            if (!getIntent().getBooleanExtra("confirm", false)) {
                startActivity(new Intent(this, (Class<?>) MainActivity.class));
            } else {
                startActivity(new Intent(this, (Class<?>) AddPasswordActivity.class));
            }
            finishAffinity();
            return;
        }
        Toast.makeText(this, getResources().getString(R.string.wrong_answer), Toast.LENGTH_SHORT).show();
    }

    private void setUpTheme() {
        AppTheme appTheme = new ThemesHandler().getAppTheme(this);
        try {
            if (appTheme.getBgImg() != 0) {
                this.binding.parentLayout.setBackground(getResources().getDrawable(appTheme.getBgImg()));
            }
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
        }
        if (appTheme.isDark()) {
            this.binding.questionTv.setTextColor(getResources().getColor(R.color.white));
        }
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
        if (AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            return;
        }
        new LockDialogUtil(this).showDialog();
    }

    @SuppressLint({"ResourceType"})
    private void setQuestionsSpinner() {
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, R.layout.custom_spinner_item, this.questionSpinnerString);

        arrayAdapter.setDropDownViewResource(R.layout.custom_spinner_item);

        this.binding.questionsSpinner.setAdapter((SpinnerAdapter) arrayAdapter);
    }
}
