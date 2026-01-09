package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.Adapters.SliderAdapter;

import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.OtherViews;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.ThemeUtils;
import com.example.Moodtracker.databinding.ActivityImagesSliderBinding;
import java.util.ArrayList;
import java.util.List;

import demo.ads.GoogleAds;


public class ImagesSliderActivity extends AppCompatActivity {
    ActivityImagesSliderBinding binding;

    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = ActivityImagesSliderBinding.inflate(getLayoutInflater());
        setTheme(ThemeUtils.getColorTheme(this));
        setContentView(this.binding.getRoot());

    
               if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        this.binding.backBtn.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                ImagesSliderActivity.this.viewof(view);
            }
        });
        Intent intent = getIntent();
        String stringExtra = intent.getStringExtra("id");
        int intExtra = intent.getIntExtra("position", 0);
        List<OtherViews> otherViewsWithId = new DbHandler(this).getOtherViewsWithId(stringExtra);
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < otherViewsWithId.size(); i++) {
            if (otherViewsWithId.get(i).getViewResourceId() == R.layout.new_image_view) {
                arrayList.add(otherViewsWithId.get(i).getImgCode());
            }
        }
        this.binding.viewPager.setAdapter(new SliderAdapter(arrayList, this));
        this.binding.viewPager.setCurrentItem(intExtra);
    }

    public void viewof(View view) {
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
