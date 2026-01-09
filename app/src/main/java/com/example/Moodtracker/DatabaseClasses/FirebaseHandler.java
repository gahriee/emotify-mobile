package com.example.Moodtracker.DatabaseClasses;

import android.content.Context;
import android.util.Log;

import com.example.Moodtracker.DatabaseClasses.Entities.Favourites;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.Entities.OtherViews;
import com.example.Moodtracker.Utils.AuthUtil;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;

public class FirebaseHandler {
    private static final String TAG = "FirebaseHandler";
    private static FirebaseHandler instance;
    private final FirebaseFirestore db;
    private final Context context;

    // Collection names
    private static final String NOTES_COLLECTION = "notes";
    private static final String OTHER_VIEWS_COLLECTION = "other_views";
    private static final String FAVOURITES_COLLECTION = "favourites";

    // Private constructor to enforce singleton pattern
    private FirebaseHandler(Context context) {
        this.context = context;
        this.db = FirebaseFirestore.getInstance();
    }

    // Get singleton instance
    public static synchronized FirebaseHandler getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseHandler(context.getApplicationContext());
        }
        return instance;
    }

    // Add a note to Firestore
    public void addNote(Notes note, final FirestoreCallback<Void> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        Map<String, Object> noteMap = new HashMap<>();
        noteMap.put(Params.KEY_TITLE, note.getTitle());
        noteMap.put(Params.KEY_DESC, note.getDesc());
        noteMap.put(Params.KEY_DATE, note.getDate());
        noteMap.put(Params.KEY_TIME, note.getTime());
        noteMap.put(Params.KEY_MOOD, note.getMood());
        noteMap.put(Params.KEY_EMOJI, note.getEmoji() != null ? note.getEmoji() : "😃");
        noteMap.put("noteId", note.getId());
        noteMap.put("userId", userId);
        noteMap.put("createdAt", System.currentTimeMillis());

        db.collection(NOTES_COLLECTION)
                .add(noteMap)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d(TAG, "Note added with ID: " + documentReference.getId());
                        if (callback != null) {
                            callback.onSuccess(null);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error adding note", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Update a note in Firestore
    public void updateNote(Notes note, final FirestoreCallback<Void> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        db.collection(NOTES_COLLECTION)
                .whereEqualTo("noteId", note.getId())
                .whereEqualTo("userId", userId) // Only update user's own notes
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                            
                            Map<String, Object> updateMap = new HashMap<>();
                            updateMap.put(Params.KEY_TITLE, note.getTitle());
                            updateMap.put(Params.KEY_DESC, note.getDesc());
                            updateMap.put(Params.KEY_DATE, note.getDate());
                            updateMap.put(Params.KEY_TIME, note.getTime());
                            updateMap.put(Params.KEY_MOOD, note.getMood());
                            updateMap.put(Params.KEY_EMOJI, note.getEmoji() != null ? note.getEmoji() : "😃");
                            updateMap.put("updatedAt", System.currentTimeMillis());
                            
                            documentSnapshot.getReference().update(updateMap)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            Log.d(TAG, "Note updated successfully");
                                            if (callback != null) {
                                                callback.onSuccess(null);
                                            }
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e(TAG, "Error updating note", e);
                                            if (callback != null) {
                                                callback.onError(e.getMessage());
                                            }
                                        }
                                    });
                        } else {
                            if (callback != null) {
                                callback.onError("Note not found in Firestore or you don't have permission");
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error finding note to update", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Delete a note from Firestore
    public void deleteNote(String noteId, final FirestoreCallback<Void> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        db.collection(NOTES_COLLECTION)
                .whereEqualTo("noteId", Integer.parseInt(noteId))
                .whereEqualTo("userId", userId) // Only delete user's own notes
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                            documentSnapshot.getReference().delete()
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            Log.d(TAG, "Note deleted successfully");
                                            if (callback != null) {
                                                callback.onSuccess(null);
                                            }
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e(TAG, "Error deleting note", e);
                                            if (callback != null) {
                                                callback.onError(e.getMessage());
                                            }
                                        }
                                    });
                        } else {
                            if (callback != null) {
                                callback.onSuccess(null); // Note doesn't exist, consider it deleted
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error finding note to delete", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Get all notes from Firestore for current user
    public void getAllNotes(final FirestoreCallback<List<Notes>> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        try {
            // Temporarily use a query without ordering to avoid index errors
            // Note: To fix this permanently, follow the link in the error message to create the required index
            db.collection(NOTES_COLLECTION)
                    .whereEqualTo("userId", userId) // Only get user's own notes
                    .get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                            List<Notes> notesList = new ArrayList<>();
                            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                Notes note = new Notes();
                                note.setId(document.getLong("noteId").intValue());
                                note.setTitle(document.getString(Params.KEY_TITLE));
                                note.setDesc(document.getString(Params.KEY_DESC));
                                note.setDate(document.getString(Params.KEY_DATE));
                                note.setTime(document.getString(Params.KEY_TIME));
                                note.setMood(document.getLong(Params.KEY_MOOD).intValue());
                                
                                // Get emoji field with fallback
                                String emoji = document.getString(Params.KEY_EMOJI);
                                note.setEmoji(emoji != null ? emoji : "😃");
                                
                                notesList.add(note);
                            }
                            
                            // Sort the list manually based on creation time (if available)
                            // This is a temporary solution until the proper index is created
                            Collections.sort(notesList, new Comparator<Notes>() {
                                @Override
                                public int compare(Notes n1, Notes n2) {
                                    // Simple date/time-based sort as a fallback
                                    String[] date1 = n1.getDate().split("/");
                                    String[] date2 = n2.getDate().split("/");
                                    
                                    // Compare years first
                                    int year1 = Integer.parseInt(date1[2]);
                                    int year2 = Integer.parseInt(date2[2]);
                                    if (year1 != year2) return year2 - year1; // Descending
                                    
                                    // Then months
                                    int month1 = Integer.parseInt(date1[1]);
                                    int month2 = Integer.parseInt(date2[1]);
                                    if (month1 != month2) return month2 - month1; // Descending
                                    
                                    // Then days
                                    int day1 = Integer.parseInt(date1[0]);
                                    int day2 = Integer.parseInt(date2[0]);
                                    if (day1 != day2) return day2 - day1; // Descending
                                    
                                    // Finally by time if available
                                    return n2.getTime().compareTo(n1.getTime()); // Descending
                                }
                            });
                            
                            if (callback != null) {
                                callback.onSuccess(notesList);
                            }
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Error getting notes", e);
                            if (callback != null) {
                                callback.onError(e.getMessage());
                            }
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in getAllNotes", e);
            if (callback != null) {
                callback.onError("Error getting notes: " + e.getMessage());
            }
        }
    }

    // Add other view to Firestore
    public void addOtherView(OtherViews otherView, final FirestoreCallback<String> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        Map<String, Object> viewMap = new HashMap<>();
        viewMap.put(Params.KEY_VIEW_RESOURCE_ID, otherView.getViewResourceId());
        viewMap.put(Params.KEY_RECORDING_NAME, otherView.getRecordingName());
        viewMap.put(Params.KEY_RECORDING_PATH, otherView.getRecordingPath());
        viewMap.put(Params.KEY_IMG_CODE, otherView.getImgCode());
        viewMap.put(Params.KEY_NOTE_ID, otherView.getNoteId());
        viewMap.put(Params.KEY_IMG_DESC, otherView.getImgDescription());
        viewMap.put(Params.KEY_RECORDING_DESC, otherView.getRecordingDescription());
        viewMap.put("viewId", otherView.getViewId());
        viewMap.put("userId", userId);
        viewMap.put("createdAt", System.currentTimeMillis());

        db.collection(OTHER_VIEWS_COLLECTION)
                .add(viewMap)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d(TAG, "Other view added with ID: " + documentReference.getId());
                        if (callback != null) {
                            callback.onSuccess(documentReference.getId());
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error adding other view", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Delete other view from Firestore
    public void deleteOtherView(String viewId, final FirestoreCallback<Void> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        db.collection(OTHER_VIEWS_COLLECTION)
                .whereEqualTo("viewId", Integer.parseInt(viewId))
                .whereEqualTo("userId", userId) // Only delete user's own views
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                            documentSnapshot.getReference().delete()
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            Log.d(TAG, "Other view deleted successfully");
                                            if (callback != null) {
                                                callback.onSuccess(null);
                                            }
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e(TAG, "Error deleting other view", e);
                                            if (callback != null) {
                                                callback.onError(e.getMessage());
                                            }
                                        }
                                    });
                        } else {
                            if (callback != null) {
                                callback.onSuccess(null); // Other view doesn't exist, consider it deleted
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error finding other view to delete", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Get all other views from Firestore for current user
    public void getAllOtherViews(final FirestoreCallback<List<OtherViews>> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        db.collection(OTHER_VIEWS_COLLECTION)
                .whereEqualTo("userId", userId) // Only get user's own views
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<OtherViews> viewsList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            OtherViews view = new OtherViews();
                            view.setViewId(document.getLong("viewId").intValue());
                            view.setViewResourceId(document.getLong(Params.KEY_VIEW_RESOURCE_ID).intValue());
                            view.setNoteId(document.getString(Params.KEY_NOTE_ID));
                            view.setImgCode(document.getString(Params.KEY_IMG_CODE));
                            view.setRecordingName(document.getString(Params.KEY_RECORDING_NAME));
                            view.setRecordingPath(document.getString(Params.KEY_RECORDING_PATH));
                            view.setImgDescription(document.getString(Params.KEY_IMG_DESC));
                            view.setRecordingDescription(document.getString(Params.KEY_RECORDING_DESC));
                            viewsList.add(view);
                        }
                        if (callback != null) {
                            callback.onSuccess(viewsList);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error getting other views", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Add favourite to Firestore
    public void addFavourite(Favourites favourite, final FirestoreCallback<String> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        Map<String, Object> favMap = new HashMap<>();
        favMap.put(Params.KEY_NOTE_ID, favourite.getNotesId());
        favMap.put("favId", favourite.getId());
        favMap.put("userId", userId);
        favMap.put("createdAt", System.currentTimeMillis());

        db.collection(FAVOURITES_COLLECTION)
                .add(favMap)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d(TAG, "Favourite added with ID: " + documentReference.getId());
                        if (callback != null) {
                            callback.onSuccess(documentReference.getId());
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error adding favourite", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Delete favourite from Firestore
    public void deleteFavourite(String favId, final FirestoreCallback<Void> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        db.collection(FAVOURITES_COLLECTION)
                .whereEqualTo("favId", Integer.parseInt(favId))
                .whereEqualTo("userId", userId) // Only delete user's own favourites
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                            documentSnapshot.getReference().delete()
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            Log.d(TAG, "Favourite deleted successfully");
                                            if (callback != null) {
                                                callback.onSuccess(null);
                                            }
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e(TAG, "Error deleting favourite", e);
                                            if (callback != null) {
                                                callback.onError(e.getMessage());
                                            }
                                        }
                                    });
                        } else {
                            if (callback != null) {
                                callback.onSuccess(null); // Favourite doesn't exist, consider it deleted
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error finding favourite to delete", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Get all favourites from Firestore for current user
    public void getAllFavourites(final FirestoreCallback<List<Favourites>> callback) {
        // Get current user ID
        String userId = AuthUtil.getCurrentUserId();
        if (userId == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }

        db.collection(FAVOURITES_COLLECTION)
                .whereEqualTo("userId", userId) // Only get user's own favourites
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<Favourites> favList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Favourites fav = new Favourites();
                            fav.setId(document.getLong("favId").intValue());
                            fav.setNotesId(document.getString(Params.KEY_NOTE_ID));
                            favList.add(fav);
                        }
                        if (callback != null) {
                            callback.onSuccess(favList);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error getting favourites", e);
                        if (callback != null) {
                            callback.onError(e.getMessage());
                        }
                    }
                });
    }

    // Sync all SQLite data to Firestore
    public void syncAllData(List<Notes> notes, List<OtherViews> otherViews, List<Favourites> favourites, 
                            final FirestoreCallback<Void> callback) {
        
        // Check if user is logged in
        if (AuthUtil.getCurrentUserId() == null) {
            if (callback != null) {
                callback.onError("User not logged in");
            }
            return;
        }
        
        // Counter to track completion of all operations
        final int[] totalOperations = {notes.size() + otherViews.size() + favourites.size()};
        final int[] completedOperations = {0};
        final boolean[] hasError = {false};
        final String[] errorMessage = {null};
        
        // Helper function as a Runnable to check if all operations are complete
        Runnable checkCompletion = new Runnable() {
            @Override
            public void run() {
                if (completedOperations[0] >= totalOperations[0]) {
                    if (hasError[0]) {
                        if (callback != null) {
                            callback.onError(errorMessage[0]);
                        }
                    } else {
                        if (callback != null) {
                            callback.onSuccess(null);
                        }
                    }
                }
            }
        };

        // Sync Notes
        for (Notes note : notes) {
            addNote(note, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    synchronized (completedOperations) {
                        completedOperations[0]++;
                        checkCompletion.run();
                    }
                }

                @Override
                public void onError(String error) {
                    synchronized (hasError) {
                        hasError[0] = true;
                        errorMessage[0] = error;
                        completedOperations[0]++;
                        checkCompletion.run();
                    }
                }
            });
        }

        // Sync OtherViews
        for (OtherViews view : otherViews) {
            addOtherView(view, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    synchronized (completedOperations) {
                        completedOperations[0]++;
                        checkCompletion.run();
                    }
                }

                @Override
                public void onError(String error) {
                    synchronized (hasError) {
                        hasError[0] = true;
                        errorMessage[0] = error;
                        completedOperations[0]++;
                        checkCompletion.run();
                    }
                }
            });
        }

        // Sync Favourites
        for (Favourites favourite : favourites) {
            addFavourite(favourite, new FirestoreCallback<String>() {
                @Override
                public void onSuccess(String result) {
                    synchronized (completedOperations) {
                        completedOperations[0]++;
                        checkCompletion.run();
                    }
                }

                @Override
                public void onError(String error) {
                    synchronized (hasError) {
                        hasError[0] = true;
                        errorMessage[0] = error;
                        completedOperations[0]++;
                        checkCompletion.run();
                    }
                }
            });
        }
        
        // Handle case when there are no operations to perform
        if (totalOperations[0] == 0 && callback != null) {
            callback.onSuccess(null);
        }
    }

    // Callback interface for Firestore operations
    public interface FirestoreCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
} 