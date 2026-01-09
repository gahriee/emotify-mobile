package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.ThemeUtils;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityAddPasswordBinding;

import demo.ads.GoogleAds;


public class AddPasswordActivity extends AppCompatActivity implements View.OnClickListener {
    private static final int PASSWORD_LIMIT = 4;
    ActivityAddPasswordBinding binding;
    private String key = "";
    private String confirmation_key = "";
    private boolean isConfirmation = false;

    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityAddPasswordBinding inflate = ActivityAddPasswordBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());

    

        setTheme(ThemeUtils.getColorTheme(this));
        setContentView(this.binding.getRoot());
               if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        getWindow().addFlags(1024);
    }

    @Override 
    public void onResume() {
        super.onResume();
        setUpPinKeyboard();
    }

    @Override 
    public void onBackPressed() {
        super.onBackPressed();

        setResult(-1, new Intent());
        finish();
    }

    @Override 
    public void onPause() {
        super.onPause();
    }

    private void setUpPinKeyboard() {
        LinearLayout linearLayout = this.binding.passcodeView.inputArea;
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            LinearLayout linearLayout2 = (LinearLayout) linearLayout.getChildAt(i);
            for (int i2 = 0; i2 < linearLayout2.getChildCount(); i2++) {
                linearLayout2.getChildAt(i2).setOnClickListener(this);
            }
        }
        this.binding.tryAgainBtn.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                AddPasswordActivity.this.tryAgainBtnview(view);
            }
        });
        cleanBoard();
    }

    public void tryAgainBtnview(View view) {
        this.binding.tryAgainBtn.setVisibility(View.GONE);
        this.confirmation_key = "";
        cleanBoard();
    }

    public void cleanBoard() {
        this.binding.passcodeView.pinInp.removeAllViews();
        for (int i = 0; i < 4; i++) {
            ImageView imageView = new ImageView(this);
            imageView.setImageResource(R.drawable.empty_dot);
            this.binding.passcodeView.pinInp.addView(imageView);
        }
    }

    private void addPinDot() {
        ImageView imageView;
        if (!this.isConfirmation) {
            imageView = (ImageView) this.binding.passcodeView.pinInp.getChildAt(this.key.length());
        } else {
            imageView = (ImageView) this.binding.passcodeView.pinInp.getChildAt(this.confirmation_key.length());
        }
        if (imageView != null) {
            imageView.setImageResource(R.drawable.filled_dot);
        }
    }

    private void removePinDot() {
        ImageView imageView;
        if (!this.isConfirmation) {
            imageView = (ImageView) this.binding.passcodeView.pinInp.getChildAt(this.key.length());
        } else {
            imageView = (ImageView) this.binding.passcodeView.pinInp.getChildAt(this.confirmation_key.length());
        }
        if (imageView != null) {
            imageView.setImageResource(R.drawable.empty_dot);
        }
    }

    private String removeLastChar(String str) {
        return str.length() > 0 ? str.substring(0, str.length() - 1) : str;
    }

    @Override 
    public void onClick(final View view) {
        if (this.binding.tryAgainBtn.getVisibility() == View.GONE) {
            if (!this.isConfirmation) {
                if (view.getId() == R.id.cancelImg) {
                    this.key = removeLastChar(this.key);
                    removePinDot();
                    return;
                } else {
                    if (this.key.length() < 3) {
                        addPinDot();
                        this.key += ((TextView) view).getText().toString();
                        return;
                    }
                    if (this.key.length() <= 4) {
                        new Handler().postDelayed(new Runnable() { 
                            @Override 
                            public void run() {
                                AddPasswordActivity.this.isConfirmation = true;
                                AddPasswordActivity.this.binding.headingTv.setText(R.string.confirm_password);
                                AddPasswordActivity.this.cleanBoard();
                                AddPasswordActivity addPasswordActivity = AddPasswordActivity.this;
                                addPasswordActivity.key = AddPasswordActivity.this.key + ((TextView) view).getText().toString();
                                AddPasswordActivity.this.cleanBoard();
                            }
                        }, 400L);
                        return;
                    }
                    return;
                }
            }
            if (view.getId() == R.id.cancelImg) {
                this.confirmation_key = removeLastChar(this.confirmation_key);
                removePinDot();
                return;
            }
            if (this.confirmation_key.length() < 3) {
                addPinDot();
                this.confirmation_key += ((TextView) view).getText().toString();
                return;
            }
            addPinDot();
            String str = this.confirmation_key + ((TextView) view).getText().toString();
            this.confirmation_key = str;
            if (this.key.equals(str)) {
                Intent intent = new Intent(this, (Class<?>) PasswordQuestionsActivity.class);
                intent.putExtra("key", this.key);
                intent.putExtra("edit", true);
                startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
                return;
            }
            this.binding.tryAgainBtn.setVisibility(View.VISIBLE);
            cleanBoard();
        }
    }
}
