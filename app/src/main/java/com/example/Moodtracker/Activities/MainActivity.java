package com.example.Moodtracker.Activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.CursorWindow;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.Fragments.CalendarFragment;
import com.example.Moodtracker.Fragments.HomeFragment;
import com.example.Moodtracker.Fragments.InsightsFragment;
import com.example.Moodtracker.Fragments.SettingsFragment;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.FirebaseUtil;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationBarView;
import java.lang.reflect.Field;
import demo.ads.GoogleAds;


public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    private LockDialogUtil dialogUtil;
    public boolean isRated;
    String notesDate;
    public boolean visited;
    private boolean showDialog = true;
    private static final String TAG = "MainActivity";

    @Override
    
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityMainBinding inflate = ActivityMainBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());

        // Initialize Firebase
        initializeFirebase();

        this.dialogUtil = new LockDialogUtil(this);
        AppTheme appTheme = new ThemesHandler().getAppTheme(this);
        Utils.makeTransparentStatusBar(this);
        try {
            Field declaredField = CursorWindow.class.getDeclaredField("sCursorWindowSize");
            declaredField.setAccessible(true);
            declaredField.set(null, 104857600);
        } catch (Exception e) {
            e.printStackTrace();
        }
               if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        this.isRated = getIntent().getBooleanExtra("rated", false);
        this.visited = getIntent().getBooleanExtra("visited", false);
        getSupportFragmentManager().beginTransaction().replace(R.id.parentLayout, new HomeFragment()).commit();
        this.binding.bottomNavigationView.setSelectedItemId(R.id.menu_home);
        int themeColor = appTheme.getThemeColor();
        if (appTheme.getBgImg() != 0) {
            this.binding.parentLayoutMain.setBackground(getResources().getDrawable(appTheme.getBgImg()));
        } else {
            this.binding.parentLayoutMain.setBackgroundColor(getResources().getColor(appTheme.getBgColor()));
        }
        if (appTheme.isDark()) {
            this.binding.bottomNavigationView.setItemIconTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
        }
        if (!AppInformationUtils.getRippleInformation(this)) {
            this.binding.layoutRipplepulse.startRippleAnimation();
        } else {
            this.binding.layoutRipplepulse.stopRippleAnimation();
        }
        this.binding.bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() { 
            @Override
            
            public  boolean onNavigationItemSelected(MenuItem menuItem) {
                return MainActivity.this.m132x920eb6d3(menuItem);
            }
        });
        this.binding.fab.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(themeColor)));
        this.binding.fab.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public  void onClick(View view) {
                MainActivity.this.viewgetselect(view);
            }
        });
        
        // Add a long click listener for sync to Firebase
        this.binding.fab.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                syncDataToFirebase();
                return true;
            }
        });
    }
    
    /**
     * Initialize Firebase for the app
     */
    private void initializeFirebase() {
        try {
            FirebaseUtil.initFirebase(getApplicationContext());
            Log.d(TAG, "Firebase initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            Toast.makeText(this, "Error initializing Firebase", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Sync all app data to Firebase Firestore
     */
    private void syncDataToFirebase() {
        FirebaseUtil.syncToFirestore(this, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d(TAG, "Data synced to Firebase successfully");
                Toast.makeText(MainActivity.this, "Data synced to cloud", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error syncing data to Firebase: " + error);
                Toast.makeText(MainActivity.this, "Error syncing data: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public boolean m132x920eb6d3(MenuItem menuItem) {
        Fragment homeFragment;
        this.visited = false;

        
        int itemId = menuItem.getItemId();
        if (itemId == R.id.menu_home) {
            homeFragment = new HomeFragment();
        } else if (itemId == R.id.menu_calendar) {
            homeFragment = new CalendarFragment(new CalendarFragment.DataChangeLisntener() { 
                @Override 
                public final void onDateChanged(String str) {
                    MainActivity.this.mainact(str);
                }
            });
        } else if (itemId == R.id.menu_insights) {
            homeFragment = new InsightsFragment();
        } else if (itemId == R.id.menu_settings) {
            homeFragment = new SettingsFragment();
        } else {
            homeFragment = new HomeFragment();
        }
        getSupportFragmentManager().beginTransaction().replace(R.id.parentLayout, homeFragment).commit();
        return true;
    }

    public void mainact(String str) {
        this.notesDate = str;
    }

    @SuppressLint("WrongConstant")
    public void viewgetselect(View view) {
        int selectedItemId = this.binding.bottomNavigationView.getSelectedItemId();
        AppInformationUtils.setRippleInformation(this, true);
        Intent intent = new Intent(this, (Class<?>) AddNoteActivity.class);
        if (selectedItemId == R.id.menu_calendar) {
            AppInformationUtils.setRippleInformation(this, true);
            String[] split = this.notesDate.split("/");
            String trim = split[0].trim();
            String trim2 = split[1].trim();
            String trim3 = split[2].trim();
            intent.setFlags(131072);
            intent.putExtra("edit", true);
            intent.putExtra("calendarFragmentDay", trim);
            intent.putExtra("calendarFragmentMonth", trim2);
            intent.putExtra("calendarFragmentYear", trim3);
        }
        startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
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

    @Override 
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, SeconMain.class));

    }

    @Override 
    protected void onRestart() {
        if (AppInformationUtils.getPasswordEnabled(this) && this.showDialog && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            this.dialogUtil.showDialog();
        }
        super.onRestart();
    }
}
