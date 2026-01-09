package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.Moodtracker.Adapters.NotesAdapter;

import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Favourites;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityFavouritesBinding;
import java.util.ArrayList;
import java.util.List;

import demo.ads.GoogleAds;


public class FavouritesActivity extends AppCompatActivity {
    ActivityFavouritesBinding binding;
    DbHandler dbHandler;
    private boolean showDialog = true;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityFavouritesBinding inflate = ActivityFavouritesBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());


        Utils.makeTransparentStatusBar(this);
        AppTheme appTheme = new ThemesHandler().getAppTheme(this);
        try {
            if (appTheme.getBgImg() != 0) {
                this.binding.parentLayout.setBackground(getResources().getDrawable(appTheme.getBgImg()));
            }
        } catch (Resources.NotFoundException e) {
            this.binding.parentLayout.setBackground(getResources().getDrawable(R.drawable.theme12_bg));
        }
        if (appTheme.isDark()) {

            Utils.setTint(this.binding.cancelBtn, R.color.white, this);
        }
               if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        this.binding.cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                FavouritesActivity.this.onBackPressedon(view);
            }
        });
        this.dbHandler = new DbHandler(this);
    }

    public void onBackPressedon(View view) {
        onBackPressed();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        setResult(-1, new Intent());
        finish();
    }

    @Override
    public void onResume() {
        super.onResume();
        getData();
    }

    @Override
    public void onPause() {
        super.onPause();
        this.showDialog = true;
    }

    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && i == 222) {
            this.showDialog = false;
        }
    }

    public void getData() {
        AppTheme appTheme = new ThemesHandler().getAppTheme(this);
        List<Favourites> allFavourites = this.dbHandler.getAllFavourites();
        if (allFavourites.size() > 0) {
            ArrayList arrayList = new ArrayList();
            for (Favourites favourites : allFavourites) {
                arrayList.add(this.dbHandler.getNoteById(Integer.parseInt(favourites.getNotesId())));
            }
            this.binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
            this.binding.recyclerView.setAdapter(new NotesAdapter(arrayList, appTheme, this) {
                @Override
                public void onNoteDeleted() {
                    FavouritesActivity.this.getData();
                }
            });
            this.binding.recyclerView.setVisibility(View.VISIBLE);
            this.binding.emptyTv.setVisibility(View.GONE);
            return;
        }
        this.binding.emptyTv.setVisibility(View.VISIBLE);
        this.binding.recyclerView.setVisibility(View.GONE);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (AppInformationUtils.getPasswordEnabled(this) && this.showDialog && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            new LockDialogUtil(this).showDialog();
        }
    }
}
