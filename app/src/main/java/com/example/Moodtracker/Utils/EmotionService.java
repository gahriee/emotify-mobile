package com.example.Moodtracker.Utils;

import android.content.Context;
import android.util.Log;

import com.example.Moodtracker.Models.Emotion;
import com.example.Moodtracker.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;

/**
 * Service class to handle fetching emotions from Firebase
 */
public class EmotionService {
    private static final String TAG = "EmotionService";
    private static final String EMOTIONS_COLLECTION = "emotions";
    
    private final FirebaseFirestore db;
    private final Context context;
    
    // Map to store emoji to resource ID mappings
    private final Map<String, Integer> emojiResourceMap;
    
    public EmotionService(Context context) {
        this.context = context;
        
        // Ensure Firebase is initialized
        try {
            // Check if Firebase is already initialized to avoid re-initialization
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context);
            }
            this.db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            throw e;
        }
        
        // Initialize emoji to resource ID mapping
        this.emojiResourceMap = initEmojiResourceMap();
    }
    
    /**
     * Initialize mapping between emoji icons and resource IDs
     */
    private Map<String, Integer> initEmojiResourceMap() {
        Map<String, Integer> map = new HashMap<>();
        
        // Common emoji mappings - map these to our drawable resources
        map.put("😃", R.drawable.m_exiting);
        map.put("😊", R.drawable.m1);
        map.put("😌", R.drawable.m2);
        map.put("😐", R.drawable.m3);
        map.put("😴", R.drawable.m4);
        map.put("🥱", R.drawable.m5);
        map.put("😢", R.drawable.m6);
        map.put("😠", R.drawable.m7);
        map.put("😰", R.drawable.m8);
        map.put("😫", R.drawable.m9);
        
        return map;
    }
    
    /**
     * Fetch emotions from Firebase Firestore
     * @param callback Callback to handle the result
     */
    public void fetchEmotions(final EmotionCallback callback) {
        try {
            db.collection(EMOTIONS_COLLECTION)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            List<Emotion> emotions = new ArrayList<>();
                            
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                try {
                                    Emotion emotion = document.toObject(Emotion.class);
                                    emotion.setId(document.getId());
                                    
                                    // Assign a resource ID based on the emoji icon
                                    String icon = emotion.getIcon();
                                    if (icon != null && emojiResourceMap.containsKey(icon)) {
                                        emotion.setResourceId(emojiResourceMap.get(icon));
                                    } else {
                                        // Default to first mood if no mapping exists
                                        emotion.setResourceId(Constants.moodsArr[0]);
                                    }
                                    
                                    emotions.add(emotion);
                                    Log.d(TAG, "Emotion: " + emotion.getDescription() + " with icon: " + emotion.getIcon());
                                } catch (Exception e) {
                                    Log.e(TAG, "Error parsing emotion document: " + e.getMessage());
                                }
                            }
                            
                            if (emotions.isEmpty()) {
                                // If no emotions found in Firebase, use default ones
                                Log.d(TAG, "No emotions found in Firebase, using defaults");
                                callback.onSuccess(getDefaultEmotions());
                            } else {
                                callback.onSuccess(emotions);
                            }
                        } else {
                            Log.e(TAG, "Error getting emotions: ", task.getException());
                            callback.onError("Error fetching emotions: " + 
                                    (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                            
                            // Provide default emotions as fallback
                            callback.onSuccess(getDefaultEmotions());
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch emotions: " + e.getMessage());
                    callback.onError("Failed to fetch emotions: " + e.getMessage());
                    callback.onSuccess(getDefaultEmotions());
                });
        } catch (Exception e) {
            Log.e(TAG, "Exception in fetchEmotions: " + e.getMessage());
            e.printStackTrace();
            callback.onError("Exception in fetchEmotions: " + e.getMessage());
            callback.onSuccess(getDefaultEmotions());
        }
    }
    
    /**
     * Get default emotions as fallback
     * @return List of default emotions
     */
    private List<Emotion> getDefaultEmotions() {
        List<Emotion> defaultEmotions = new ArrayList<>();
        
        // Map the static drawable resources to Emotion objects
        int[] moodResources = Constants.moodsArr;
        String[] descriptions = {"Excited", "Happy", "Content", "Calm", "Tired", "Bored", 
                                "Sad", "Angry", "Anxious", "Stressed"};
        String[] icons = {"😃", "😊", "😌", "😐", "😴", "🥱", "😢", "😠", "😰", "😫"};
        
        // Create default emotions (use at most 10 or the length of the resources array)
        int count = Math.min(10, moodResources.length);
        for (int i = 0; i < count; i++) {
            Emotion emotion = new Emotion();
            emotion.setId("default_" + i);
            emotion.setDescription(i < descriptions.length ? descriptions[i] : "Mood " + (i + 1));
            emotion.setIcon(i < icons.length ? icons[i] : "😶");
            emotion.setName("Default");
            emotion.setResourceId(moodResources[i]);
            defaultEmotions.add(emotion);
        }
        
        return defaultEmotions;
    }
    
    /**
     * Callback interface for emotion fetching
     */
    public interface EmotionCallback {
        void onSuccess(List<Emotion> emotions);
        void onError(String errorMessage);
    }
} 