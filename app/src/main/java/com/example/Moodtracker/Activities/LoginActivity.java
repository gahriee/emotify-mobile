package com.example.Moodtracker.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.Utils.FirebaseUtil;
import com.example.Moodtracker.Utils.Utils;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    
    private TextInputEditText emailInput, passwordInput;
    private Button loginButton;
    private TextView registerLink, forgotPasswordLink, skipLoginLink;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        // Hide action bar (just to be extra sure)
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        // Initialize Firebase
        FirebaseUtil.initFirebase(this);
        AuthUtil.initAuth();
        
        // Make status bar transparent
        Utils.makeTransparentStatusBar(this);
        
        // Check if already logged in
        if (AuthUtil.isLoggedIn()) {
            startMainActivity();
            return;
        }
        
        // Initialize views
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);
        forgotPasswordLink = findViewById(R.id.forgotPasswordLink);
        skipLoginLink = findViewById(R.id.skipLoginLink);
        progressBar = findViewById(R.id.loginProgressBar);
        
        // Set up click listeners
        loginButton.setOnClickListener(v -> loginUser());
        registerLink.setOnClickListener(v -> openRegisterActivity());
        forgotPasswordLink.setOnClickListener(v -> openForgotPasswordDialog());
        skipLoginLink.setOnClickListener(v -> startMainActivity());
    }
    
    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        
        // Validate inputs
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            emailInput.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            passwordInput.requestFocus();
            return;
        }
        
        // Show progress
        setLoading(true);
        
        // Authenticate user
        AuthUtil.loginUser(email, password, new AuthUtil.AuthCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Login successful");
                setLoading(false);
                startMainActivity();
            }
            
            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Login failed: " + errorMessage);
                setLoading(false);
                Toast.makeText(LoginActivity.this, "Login failed: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void openRegisterActivity() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
    
    private void openForgotPasswordDialog() {
        String email = emailInput.getText().toString().trim();
        
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter your email first", Toast.LENGTH_SHORT).show();
            emailInput.requestFocus();
            return;
        }
        
        setLoading(true);
        
        AuthUtil.resetPassword(email, new AuthUtil.AuthCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(LoginActivity.this, "Password reset email sent to " + email, Toast.LENGTH_LONG).show();
            }
            
            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, "Failed to send reset email: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    
    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            loginButton.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
        }
    }
} 