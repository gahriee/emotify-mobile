package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.Utils.FirebaseUtil;
import com.example.Moodtracker.Utils.Utils;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UserProfileActivity extends AppCompatActivity {
    private static final String TAG = "UserProfileActivity";

    private TextView userEmailText, userNameText, notesCountText, lastSyncText;
    private Button syncButton, logoutButton;
    private ImageView backButton;
    private ProgressBar progressBar;
    private DbHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        // Hide action bar (just to be extra sure)
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Make status bar transparent
        Utils.makeTransparentStatusBar(this);

        // Initialize views
        userEmailText = findViewById(R.id.userEmailText);
        userNameText = findViewById(R.id.userNameText);
        notesCountText = findViewById(R.id.notesCountText);
        lastSyncText = findViewById(R.id.lastSyncText);
        syncButton = findViewById(R.id.syncButton);
        logoutButton = findViewById(R.id.logoutButton);
        backButton = findViewById(R.id.backButton);
        progressBar = findViewById(R.id.profileProgressBar);
        
        dbHandler = new DbHandler(this);

        // Set up click listeners
        backButton.setOnClickListener(v -> finish());
        syncButton.setOnClickListener(v -> syncData());
        logoutButton.setOnClickListener(v -> logoutUser());

        // Load user data
        loadUserData();
        loadSyncStats();
    }

    private void loadUserData() {
        FirebaseUser user = AuthUtil.getCurrentUser();
        if (user == null) {
            // User not logged in, redirect to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Set email
        userEmailText.setText(user.getEmail());

        // Get user data from Firestore
        setLoading(true);
        FirebaseFirestore.getInstance().collection("users")
                .document(user.getUid())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        setLoading(false);
                        if (task.isSuccessful() && task.getResult() != null) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                String displayName = document.getString("displayName");
                                if (displayName != null && !displayName.isEmpty()) {
                                    userNameText.setText(displayName);
                                } else {
                                    userNameText.setText("Anonymous User");
                                }
                            } else {
                                userNameText.setText("Anonymous User");
                            }
                        } else {
                            userNameText.setText("Anonymous User");
                            Log.e(TAG, "Error getting user data", task.getException());
                        }
                    }
                });
    }

    private void loadSyncStats() {
        // Get notes count
        int notesCount = dbHandler.getNotesCount();
        notesCountText.setText("Notes: " + notesCount);
        
        // Get last sync time
        long lastSyncTime = getLastSyncTime();
        if (lastSyncTime > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            String formattedDate = sdf.format(new Date(lastSyncTime));
            lastSyncText.setText("Last Sync: " + formattedDate);
        } else {
            lastSyncText.setText("Last Sync: Never");
        }
    }
    
    private long getLastSyncTime() {
        // In a real app, you would store this in SharedPreferences
        return getSharedPreferences("EmotifyPrefs", MODE_PRIVATE)
                .getLong("last_sync_time", 0);
    }
    
    private void setLastSyncTime(long time) {
        getSharedPreferences("EmotifyPrefs", MODE_PRIVATE)
                .edit()
                .putLong("last_sync_time", time)
                .apply();
    }

    private void syncData() {
        if (!AuthUtil.isLoggedIn()) {
            Toast.makeText(this, "Please log in to sync data", Toast.LENGTH_SHORT).show();
            return;
        }
        
        setLoading(true);
        FirebaseUtil.syncToFirestore(this, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                setLoading(false);
                // Update last sync time
                setLastSyncTime(System.currentTimeMillis());
                loadSyncStats();
                Toast.makeText(UserProfileActivity.this, "Data synced successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                setLoading(false);
                Toast.makeText(UserProfileActivity.this, "Sync failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void logoutUser() {
        AuthUtil.logoutUser();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        // Navigate to login screen
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            syncButton.setEnabled(false);
            logoutButton.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            syncButton.setEnabled(true);
            logoutButton.setEnabled(true);
        }
    }
} 