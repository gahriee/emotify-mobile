package com.example.Moodtracker.Utils;

import android.content.Context;
import android.util.Log;

import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

/**
 * Utility class for Firebase operations
 */
public class FirebaseUtil {
    private static final String TAG = "FirebaseUtil";
    private static FirebaseFirestore firestore;

    /**
     * Initialize Firebase for the application
     * @param context Application context
     */
    public static void initFirebase(Context context) {
        // Ensure Firebase is initialized
        try {
            FirebaseApp.initializeApp(context);
            firestore = FirebaseFirestore.getInstance();
            
            // Configure Firestore settings
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setPersistenceEnabled(true)
                    .build();
            firestore.setFirestoreSettings(settings);
            
            // Initialize Auth
            AuthUtil.initAuth();
            
            Log.d(TAG, "Firebase initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
        }
    }

    /**
     * Get the Firestore instance
     * @return FirebaseFirestore instance
     */
    public static FirebaseFirestore getFirestore() {
        if (firestore == null) {
            throw new IllegalStateException("Firestore has not been initialized. Call initFirebase() first.");
        }
        return firestore;
    }

    /**
     * Sync all data from SQLite to Firestore
     * @param context Application context
     * @param callback Callback for success/failure
     */
    public static void syncToFirestore(Context context, FirebaseHandler.FirestoreCallback<Void> callback) {
        // Check if user is logged in
        if (!AuthUtil.isLoggedIn()) {
            if (callback != null) {
                callback.onError("User not logged in. Please log in to sync data.");
            }
            return;
        }
        
        DbHandler dbHandler = new DbHandler(context);
        dbHandler.syncAllDataToFirebase(callback);
    }

    /**
     * Import all data from Firestore to SQLite
     * @param context Application context
     * @param callback Callback for success/failure
     */
    public static void importFromFirestore(Context context, FirebaseHandler.FirestoreCallback<Void> callback) {
        // Check if user is logged in
        if (!AuthUtil.isLoggedIn()) {
            if (callback != null) {
                callback.onError("User not logged in. Please log in to import data.");
            }
            return;
        }
        
        DbHandler dbHandler = new DbHandler(context);
        dbHandler.importDataFromFirebase(callback);
    }
} 