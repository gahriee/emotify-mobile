package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.ThemeUtils;
import com.example.Moodtracker.databinding.ActivityEntryBinding;

import demo.ads.GoogleAds;


public class EntryActivity extends AppCompatActivity implements View.OnClickListener {
    ActivityEntryBinding binding;
    private boolean confirmation;
    private String key = "";

    @Override

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = ActivityEntryBinding.inflate(getLayoutInflater());
        setTheme(ThemeUtils.getColorTheme(this));
        setContentView(this.binding.getRoot());


        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        boolean booleanExtra = getIntent().getBooleanExtra("confirm", false);
        this.confirmation = booleanExtra;
        if (booleanExtra) {
            this.binding.headingTv.setText(R.string.enter_previous_password);
        }
        getWindow().setFlags(512, 512);
        if (AppInformationUtils.getUserNameAndPasswordInformation(this)[1].equals("") || !AppInformationUtils.getPasswordEnabled(this)) {
            startActivity(new Intent(this, (Class<?>) MainActivity.class));
            finish();
        }
        this.binding.forgotPasswordTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                EntryActivity.this.PasswordQuestionsActivitydd(view);
            }
        });
        setUpPinKeyboard();
    }

    public void PasswordQuestionsActivitydd(View view) {
        Intent intent = new Intent(this, (Class<?>) PasswordQuestionsActivity.class);
        intent.putExtra("confirm", this.confirmation);
        startActivity(intent);
    }

    private void matchResult() {
        if (this.key.equals(AppInformationUtils.getPasswordInformation(this))) {
            if (!getIntent().getBooleanExtra("instant", false)) {
                if (!this.confirmation) {
                    startActivity(new Intent(this, (Class<?>) MainActivity.class));
                } else {
                    startActivity(new Intent(this, (Class<?>) AddPasswordActivity.class));
                }
                finish();
                return;
            }
            onBackPressed();
            return;
        }
        this.key = "";
        this.binding.passcodeView.pinInp.removeAllViews();
        this.binding.headingTv.setText(R.string.incorrect_password);
        cleanBoard();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        setResult(-1, new Intent());
        finish();
    }

    private void setUpPinKeyboard() {
        LinearLayout linearLayout = this.binding.passcodeView.inputArea;
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            LinearLayout linearLayout2 = (LinearLayout) linearLayout.getChildAt(i);
            for (int i2 = 0; i2 < linearLayout2.getChildCount(); i2++) {
                linearLayout2.getChildAt(i2).setOnClickListener(this);
            }
        }
        cleanBoard();
    }

    private void cleanBoard() {
        this.binding.passcodeView.pinInp.removeAllViews();
        for (int i = 0; i < 4; i++) {
            ImageView imageView = new ImageView(this);
            imageView.setImageResource(R.drawable.empty_dot);
            this.binding.passcodeView.pinInp.addView(imageView);
        }
    }

    private void removePinDot() {
        ((ImageView) this.binding.passcodeView.pinInp.getChildAt(this.key.length())).setImageResource(R.drawable.empty_dot);
    }

    private void addPinDot() {
        ((ImageView) this.binding.passcodeView.pinInp.getChildAt(this.key.length())).setImageResource(R.drawable.filled_dot);
    }

    private String removeLastChar(String str) {
        return str.length() > 0 ? str.substring(0, str.length() - 1) : str;
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.cancelImg) {
            this.key = removeLastChar(this.key);
            removePinDot();
            return;
        }
        if (this.key.length() < 3) {
            addPinDot();
            this.key += ((TextView) view).getText().toString();
            return;
        }
        if (this.key.length() <= 3) {
            addPinDot();
            this.key += ((TextView) view).getText().toString();
            matchResult();
        }
    }
}
