package com.example.Moodtracker.Utils;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for Firebase Authentication operations
 */
public class AuthUtil {
    private static final String TAG = "AuthUtil";
    private static FirebaseAuth mAuth;

    /**
     * Initialize Firebase Authentication
     */
    public static void initAuth() {
        if (mAuth == null) {
            mAuth = FirebaseAuth.getInstance();
        }
    }

    /**
     * Get the current Firebase Auth instance
     * @return FirebaseAuth instance
     */
    public static FirebaseAuth getAuth() {
        if (mAuth == null) {
            initAuth();
        }
        return mAuth;
    }

    /**
     * Get the current logged in user
     * @return FirebaseUser or null if not logged in
     */
    public static FirebaseUser getCurrentUser() {
        return getAuth().getCurrentUser();
    }

    /**
     * Check if a user is currently logged in
     * @return true if logged in, false otherwise
     */
    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    /**
     * Get the current user's UID
     * @return String UID or null if not logged in
     */
    public static String getCurrentUserId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    /**
     * Register a new user with email and password
     * @param email User's email
     * @param password User's password
     * @param displayName User's display name
     * @param studentClass User's class
     * @param callback Callback for success/failure
     */
    public static void registerUser(String email, String password, String displayName, String studentClass, final AuthCallback callback) {
        getAuth().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Registration successful
                            FirebaseUser user = task.getResult().getUser();
                            
                            // Save additional user info in Firestore
                            saveUserInfo(user.getUid(), displayName, email, studentClass, new AuthCallback() {
                                @Override
                                public void onSuccess() {
                                    Log.d(TAG, "User registered successfully: " + user.getUid());
                                    if (callback != null) {
                                        callback.onSuccess();
                                    }
                                }

                                @Override
                                public void onError(String errorMessage) {
                                    Log.e(TAG, "Error saving user info: " + errorMessage);
                                    if (callback != null) {
                                        callback.onError("Registration successful but failed to save user details");
                                    }
                                }
                            });
                        } else {
                            // Registration failed
                            Log.e(TAG, "User registration failed", task.getException());
                            if (callback != null) {
                                callback.onError(task.getException() != null 
                                        ? task.getException().getMessage() 
                                        : "Registration failed");
                            }
                        }
                    }
                });
    }

    /**
     * Save user information to Firestore
     * @param userId User's UID
     * @param displayName User's display name
     * @param email User's email
     * @param studentClass User's class
     * @param callback Callback for success/failure
     */
    private static void saveUserInfo(String userId, String displayName, String email, String studentClass, final AuthCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        // Get current timestamp
        long currentTimestamp = System.currentTimeMillis();
        
        // User data for users collection
        Map<String, Object> user = new HashMap<>();
        user.put("displayName", displayName);
        user.put("email", email);
        user.put("createdAt", currentTimestamp);
        
        // Student data for students collection
        Map<String, Object> student = new HashMap<>();
        student.put("name", displayName);
        student.put("email", email);
        student.put("uid", userId);
        student.put("class", studentClass);
        student.put("status", "active");
        student.put("createdAt", currentTimestamp);
        student.put("updatedAt", currentTimestamp);
        student.put("archivedAt", null);
        student.put("reactivatedAt", null);
        
        // Save to both collections
        db.collection("users").document(userId)
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        // After users collection is updated, update students collection
                        db.collection("students").document(userId)
                                .set(student)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        if (callback != null) {
                                            callback.onSuccess();
                                        }
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        if (callback != null) {
                                            callback.onError("Failed to save student data: " + e.getMessage());
                                        }
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    /**
     * Log in a user with email and password
     * @param email User's email
     * @param password User's password
     * @param callback Callback for success/failure
     */
    public static void loginUser(String email, String password, final AuthCallback callback) {
        getAuth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Login successful
                            FirebaseUser user = task.getResult().getUser();
                            Log.d(TAG, "User logged in successfully: " + user.getUid());
                            if (callback != null) {
                                callback.onSuccess();
                            }
                        } else {
                            // Login failed
                            Log.e(TAG, "User login failed", task.getException());
                            if (callback != null) {
                                callback.onError(task.getException() != null 
                                        ? task.getException().getMessage() 
                                        : "Login failed");
                            }
                        }
                    }
                });
    }

    /**
     * Log out the current user
     */
    public static void logoutUser() {
        getAuth().signOut();
    }

    /**
     * Reset password for a user
     * @param email User's email
     * @param callback Callback for success/failure
     */
    public static void resetPassword(String email, final AuthCallback callback) {
        getAuth().sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Reset email sent
                            Log.d(TAG, "Password reset email sent");
                            if (callback != null) {
                                callback.onSuccess();
                            }
                        } else {
                            // Failed to send reset email
                            Log.e(TAG, "Failed to send password reset email", task.getException());
                            if (callback != null) {
                                callback.onError(task.getException() != null 
                                        ? task.getException().getMessage() 
                                        : "Failed to send password reset email");
                            }
                        }
                    }
                });
    }

    /**
     * Callback interface for Authentication operations
     */
    public interface AuthCallback {
        void onSuccess();
        void onError(String errorMessage);
    }
} 