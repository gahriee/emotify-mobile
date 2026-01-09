package com.example.Moodtracker.Activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.ThemeUtils;

import demo.ads.GoogleAds;

public class ExitScreen extends AppCompatActivity {

    private ImageView txt_rate, txt_no, txt_yes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exit_screen);
        getWindow().setFlags(512, 512);
        setTheme(ThemeUtils.getColorTheme(this));
               if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        GoogleAds.getInstance().addNativeView(this, findViewById(R.id.nativeLay));

        txt_rate = findViewById(R.id.txt_rate);
        txt_yes = findViewById(R.id.txt_yes);
        txt_no = findViewById(R.id.txt_no);

        txt_rate.setOnClickListener(v -> rate());
        txt_yes.setOnClickListener(v -> yes());
        txt_no.setOnClickListener(v -> no());


    }

    private void rate() {
        AppUtil.shareApp(this);
    }

    private void yes() {
        finishAffinity();
    }

    private void no() {
      onBackPressed();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
