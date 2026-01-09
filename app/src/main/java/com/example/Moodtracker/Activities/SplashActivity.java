package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.Moodtracker.R;

import demo.ads.AdsHandler;
import demo.ads.GetSmartAdmob;


public class SplashActivity extends AppCompatActivity {
    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_splash);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        String[] adsUrls = new String[]{
                getString(R.string.bnr_admob)
                , getString(R.string.native_admob)
                , getString(R.string.int_admob)
                , getString(R.string.app_open_admob)
                , getString(R.string.video_admob)
        };

        new GetSmartAdmob(this, adsUrls, (success) -> {
        }).execute();
        AdsHandler.setAdsOn(true);

        new Handler().postDelayed(new Runnable() { 
            @Override 
            public final void run() {
                SplashActivity.this.nexty();
            }
        }, 3000);
    }

    public void nexty() {
        startActivity(new Intent(this, SeconMain .class));
        finish();
    }

}
