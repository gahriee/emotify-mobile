package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivitySingleImagePreviewBinding;

import com.squareup.picasso.Picasso;

import demo.ads.GoogleAds;


public class SingleImagePreviewActivity extends AppCompatActivity {
    ActivitySingleImagePreviewBinding binding;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivitySingleImagePreviewBinding inflate = ActivitySingleImagePreviewBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());



        Utils.setStatusBarColor(R.color.black, this);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        String stringExtra = getIntent().getStringExtra("url");
        if (stringExtra != null) {
            Picasso.get().load(stringExtra).into(this.binding.imageView);
        }
        this.binding.backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                SingleImagePreviewActivity.this.onback(view);
            }
        });
    }

    public void onback(View view) {
        onBackPressed();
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
        if (!AppInformationUtils.getPasswordEnabled(this) || AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            return;
        }
        new LockDialogUtil(this).showDialog();
    }
}
