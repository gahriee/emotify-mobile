package com.example.Moodtracker.DatabaseClasses;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.Moodtracker.DatabaseClasses.Entities.Favourites;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.Entities.OtherViews;
import java.util.ArrayList;
import java.util.List;


public class DbHandler extends SQLiteOpenHelper {
    Context context;
    private static final String TAG = "DbHandler";
    private FirebaseHandler firebaseHandler;
    private static final int DB_VERSION = 2; // Increased version number for schema update

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add emoji column to notes_table
            db.execSQL("ALTER TABLE notes_table ADD COLUMN emoji TEXT DEFAULT '😃'");
        }
    }

    public DbHandler(Context context) {
        super(context, Params.DB_NAME, (SQLiteDatabase.CursorFactory) null, DB_VERSION);
        this.context = context;
        this.firebaseHandler = FirebaseHandler.getInstance(context);
    }

    @Override
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE notes_table(noteId INTEGER PRIMARY KEY,title TEXT, description TEXT, date TEXT, time TEXT, mood TEXT, emoji TEXT)");
        sQLiteDatabase.execSQL("CREATE TABLE other_views_table(view_id INTEGER PRIMARY KEY,resource_id INTEGER, noteId TEXT, image TEXT, rec_name TEXT, rec_path TEXT, img_desc TEXT, recording_desc TEXT)");
        sQLiteDatabase.execSQL("CREATE TABLE favourites_table(fav_id INTEGER PRIMARY KEY,noteId TEXT)");
    }

    public void addOtherView(OtherViews otherViews) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(Params.KEY_VIEW_RESOURCE_ID, Integer.valueOf(otherViews.getViewResourceId()));
        contentValues.put(Params.KEY_RECORDING_NAME, otherViews.getRecordingName());
        contentValues.put(Params.KEY_RECORDING_PATH, otherViews.getRecordingPath());
        contentValues.put(Params.KEY_IMG_CODE, otherViews.getImgCode());
        contentValues.put(Params.KEY_NOTE_ID, otherViews.getNoteId());
        contentValues.put(Params.KEY_IMG_DESC, otherViews.getImgDescription());
        contentValues.put(Params.KEY_RECORDING_DESC, otherViews.getRecordingDescription());
        writableDatabase.insert(Params.OTHER_VIEWS_TABLE_NAME, null, contentValues);
        writableDatabase.close();
        
        // Also add to Firebase
        firebaseHandler.addOtherView(otherViews, new FirebaseHandler.FirestoreCallback<String>() {
            @Override
            public void onSuccess(String result) {
                Log.d(TAG, "OtherView synced to Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to sync OtherView to Firebase: " + error);
            }
        });
    }

    public void addFavourite(Favourites favourites) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(Params.KEY_NOTE_ID, favourites.getNotesId());
        writableDatabase.insert(Params.FAVOURITES_TABLE_NAME, null, contentValues);
        writableDatabase.close();
        
        // Also add to Firebase
        firebaseHandler.addFavourite(favourites, new FirebaseHandler.FirestoreCallback<String>() {
            @Override
            public void onSuccess(String result) {
                Log.d(TAG, "Favourite synced to Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to sync Favourite to Firebase: " + error);
            }
        });
    }

    public List<Favourites> getAllFavourites() {
        ArrayList arrayList = new ArrayList();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM favourites_table", null);
        if (!rawQuery.moveToFirst()) {
            rawQuery.close();
            return arrayList;
        }
        do {
            Favourites favourites = new Favourites();
            favourites.setId(Integer.parseInt(rawQuery.getString(0)));
            favourites.setNotesId(rawQuery.getString(1));
            arrayList.add(favourites);
        } while (rawQuery.moveToNext());
        rawQuery.close();
        return arrayList;
    }

    public List<Favourites> getFavWithNoteId(String str) {
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Cursor rawQuery = readableDatabase.rawQuery("SELECT * FROM favourites_table WHERE noteId = " + str, null);
        if (!rawQuery.moveToFirst()) {
            rawQuery.close();
            return arrayList;
        }
        do {
            Favourites favourites = new Favourites();
            favourites.setId(Integer.parseInt(rawQuery.getString(0)));
            favourites.setNotesId(rawQuery.getString(1));
            arrayList.add(favourites);
        } while (rawQuery.moveToNext());
        rawQuery.close();
        return arrayList;
    }

    public void deleteFav(String str) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete(Params.FAVOURITES_TABLE_NAME, "fav_id=" + str, null);
        
        // Delete from Firebase too
        firebaseHandler.deleteFavourite(str, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d(TAG, "Favourite deleted from Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to delete Favourite from Firebase: " + error);
            }
        });
    }

    public List<Notes> getAllNotes() {
        ArrayList arrayList = new ArrayList();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM notes_table", null);
        if (!rawQuery.moveToFirst()) {
            rawQuery.close();
            return arrayList;
        }
        do {
            Notes notes = new Notes();
            notes.setId(Integer.parseInt(rawQuery.getString(0)));
            notes.setTitle(rawQuery.getString(1));
            notes.setDesc(rawQuery.getString(2));
            notes.setDate(rawQuery.getString(3));
            notes.setTime(rawQuery.getString(4));
            notes.setMood(Integer.parseInt(rawQuery.getString(5)));
            // Get emoji field with fallback to default
            notes.setEmoji(rawQuery.getColumnIndex("emoji") != -1 ? 
                rawQuery.getString(rawQuery.getColumnIndex("emoji")) : "😃");
            arrayList.add(notes);
        } while (rawQuery.moveToNext());
        rawQuery.close();
        return arrayList;
    }

    public Notes getNoteById(int i) {
        Notes notes = null;
        Cursor rawQuery = getReadableDatabase().rawQuery("select * from notes_table where noteId='" + i + "'", null);
        if (rawQuery != null) {
            if (rawQuery.moveToFirst()) {
                Notes notes2 = new Notes();
                notes2.setId(Integer.parseInt(rawQuery.getString(0)));
                notes2.setTitle(rawQuery.getString(1));
                notes2.setDesc(rawQuery.getString(2));
                notes2.setDate(rawQuery.getString(3));
                notes2.setTime(rawQuery.getString(4));
                notes2.setMood(Integer.parseInt(rawQuery.getString(5)));
                // Get emoji field with fallback to default
                notes2.setEmoji(rawQuery.getColumnIndex("emoji") != -1 ? 
                    rawQuery.getString(rawQuery.getColumnIndex("emoji")) : "😃");
                notes = notes2;
            }
            rawQuery.close();
        }
        return notes;
    }

    public List<OtherViews> getOtherViewsWithId(String str) {
        ArrayList arrayList = new ArrayList();
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Cursor rawQuery = readableDatabase.rawQuery("SELECT * FROM other_views_table WHERE noteId = " + str, null);
        if (!rawQuery.moveToFirst()) {
            rawQuery.close();
            return arrayList;
        }
        do {
            OtherViews otherViews = new OtherViews();
            otherViews.setViewId(Integer.parseInt(rawQuery.getString(0)));
            otherViews.setViewResourceId(Integer.parseInt(rawQuery.getString(1)));
            otherViews.setNoteId(rawQuery.getString(2));
            otherViews.setImgCode(rawQuery.getString(3));
            otherViews.setRecordingName(rawQuery.getString(4));
            otherViews.setRecordingPath(rawQuery.getString(5));
            otherViews.setImgDescription(rawQuery.getString(6));
            otherViews.setRecordingDescription(rawQuery.getString(7));
            arrayList.add(otherViews);
        } while (rawQuery.moveToNext());
        rawQuery.close();
        return arrayList;
    }

    public int getAllCount(String str) {
        return (int) DatabaseUtils.queryNumEntries(getReadableDatabase(), str);
    }
    
    /**
     * Get the total count of notes in the database
     * @return the number of notes
     */
    public int getNotesCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + Params.TABLE_NAME, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public void deleteOtherViews(String str) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete(Params.OTHER_VIEWS_TABLE_NAME, "view_id=" + str, null);
        
        // Delete from Firebase too
        firebaseHandler.deleteOtherView(str, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d(TAG, "OtherView deleted from Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to delete OtherView from Firebase: " + error);
            }
        });
    }

    public String addNote(Notes notes) {
        ContentValues contentValues = new ContentValues();
        SQLiteDatabase writableDatabase = getWritableDatabase();
        contentValues.put(Params.KEY_TITLE, notes.getTitle());
        contentValues.put(Params.KEY_DESC, notes.getDesc());
        contentValues.put(Params.KEY_DATE, notes.getDate());
        contentValues.put(Params.KEY_TIME, notes.getTime());
        contentValues.put(Params.KEY_MOOD, Integer.valueOf(notes.getMood()));
        contentValues.put(Params.KEY_EMOJI, notes.getEmoji() != null ? notes.getEmoji() : "😃");
        
        long insert = writableDatabase.insert(Params.TABLE_NAME, null, contentValues);
        writableDatabase.close();
        
        // Also add to Firebase
        notes.setId((int) insert);
        firebaseHandler.addNote(notes, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d(TAG, "Note added to Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to add Note to Firebase: " + error);
            }
        });
        
        return String.valueOf(insert);
    }

    public String updateNotes(Notes notes, String str) {
        ContentValues contentValues = new ContentValues();
        SQLiteDatabase writableDatabase = getWritableDatabase();
        contentValues.put(Params.KEY_TITLE, notes.getTitle());
        contentValues.put(Params.KEY_DESC, notes.getDesc());
        contentValues.put(Params.KEY_DATE, notes.getDate());
        contentValues.put(Params.KEY_TIME, notes.getTime());
        contentValues.put(Params.KEY_MOOD, Integer.valueOf(notes.getMood()));
        contentValues.put(Params.KEY_EMOJI, notes.getEmoji() != null ? notes.getEmoji() : "😃");
        
        String valueOf = String.valueOf(writableDatabase.update(Params.TABLE_NAME, contentValues, "noteId= ?", new String[]{str}));
        writableDatabase.close();
        
        // Update in Firebase too
        notes.setId(Integer.parseInt(str));
        firebaseHandler.updateNote(notes, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d(TAG, "Note updated in Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to update Note in Firebase: " + error);
            }
        });
        
        return valueOf;
    }

    public List<Notes> getNotesWithDate(String str) {
        ArrayList arrayList = new ArrayList();
        Cursor query = getReadableDatabase().query(Params.TABLE_NAME, null, "date = ?", new String[]{str}, null, null, null);
        if (!query.moveToFirst()) {
            query.close();
            return arrayList;
        }
        do {
            Notes notes = new Notes();
            notes.setId(Integer.parseInt(query.getString(0)));
            notes.setTitle(query.getString(1));
            notes.setDesc(query.getString(2));
            notes.setDate(query.getString(3));
            notes.setTime(query.getString(4));
            notes.setMood(Integer.parseInt(query.getString(5)));
            // Get emoji field with fallback to default
            notes.setEmoji(query.getColumnIndex("emoji") != -1 ? 
                query.getString(query.getColumnIndex("emoji")) : "😃");
            arrayList.add(notes);
        } while (query.moveToNext());
        query.close();
        return arrayList;
    }

    public void deleteNotes(String str) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete(Params.TABLE_NAME, "noteId=" + str, null);
        writableDatabase.close();
        
        // Delete from Firebase too
        firebaseHandler.deleteNote(str, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d(TAG, "Note deleted from Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to delete Note from Firebase: " + error);
            }
        });
    }
    
    // Sync all local data to Firebase
    public void syncAllDataToFirebase(final FirebaseHandler.FirestoreCallback<Void> callback) {
        List<Notes> notes = getAllNotes();
        List<Favourites> favourites = getAllFavourites();
        List<OtherViews> otherViews = new ArrayList<>();
        
        // Get all OtherViews for all notes
        for (Notes note : notes) {
            otherViews.addAll(getOtherViewsWithId(String.valueOf(note.getId())));
        }
        
        // Sync all data to Firebase
        firebaseHandler.syncAllData(notes, otherViews, favourites, callback);
    }
    
    // Import data from Firebase to local database
    public void importDataFromFirebase(final FirebaseHandler.FirestoreCallback<Void> callback) {
        // First, get all notes from Firebase
        firebaseHandler.getAllNotes(new FirebaseHandler.FirestoreCallback<List<Notes>>() {
            @Override
            public void onSuccess(List<Notes> notes) {
                SQLiteDatabase db = getWritableDatabase();
                
                // Start a transaction
                db.beginTransaction();
                try {
                    // Clear existing tables
                    db.delete(Params.TABLE_NAME, null, null);
                    db.delete(Params.OTHER_VIEWS_TABLE_NAME, null, null);
                    db.delete(Params.FAVOURITES_TABLE_NAME, null, null);
                    
                    // Insert all notes
                    for (Notes note : notes) {
                        ContentValues values = new ContentValues();
                        values.put("noteId", note.getId());
                        values.put(Params.KEY_TITLE, note.getTitle());
                        values.put(Params.KEY_DESC, note.getDesc());
                        values.put(Params.KEY_DATE, note.getDate());
                        values.put(Params.KEY_TIME, note.getTime());
                        values.put(Params.KEY_MOOD, note.getMood());
                        values.put(Params.KEY_EMOJI, note.getEmoji() != null ? note.getEmoji() : "😃");
                        db.insert(Params.TABLE_NAME, null, values);
                    }
                    
                    // Now get all other views
                    firebaseHandler.getAllOtherViews(new FirebaseHandler.FirestoreCallback<List<OtherViews>>() {
                        @Override
                        public void onSuccess(List<OtherViews> otherViews) {
                            // Insert all other views
                            for (OtherViews view : otherViews) {
                                ContentValues values = new ContentValues();
                                values.put("view_id", view.getViewId());
                                values.put(Params.KEY_VIEW_RESOURCE_ID, view.getViewResourceId());
                                values.put(Params.KEY_NOTE_ID, view.getNoteId());
                                values.put(Params.KEY_IMG_CODE, view.getImgCode());
                                values.put(Params.KEY_RECORDING_NAME, view.getRecordingName());
                                values.put(Params.KEY_RECORDING_PATH, view.getRecordingPath());
                                values.put(Params.KEY_IMG_DESC, view.getImgDescription());
                                values.put(Params.KEY_RECORDING_DESC, view.getRecordingDescription());
                                db.insert(Params.OTHER_VIEWS_TABLE_NAME, null, values);
                            }
                            
                            // Finally get all favourites
                            firebaseHandler.getAllFavourites(new FirebaseHandler.FirestoreCallback<List<Favourites>>() {
                                @Override
                                public void onSuccess(List<Favourites> favourites) {
                                    // Insert all favourites
                                    for (Favourites fav : favourites) {
                                        ContentValues values = new ContentValues();
                                        values.put("fav_id", fav.getId());
                                        values.put(Params.KEY_NOTE_ID, fav.getNotesId());
                                        db.insert(Params.FAVOURITES_TABLE_NAME, null, values);
                                    }
                                    
                                    // Mark transaction as successful
                                    db.setTransactionSuccessful();
                                    
                                    if (callback != null) {
                                        callback.onSuccess(null);
                                    }
                                }
                                
                                @Override
                                public void onError(String error) {
                                    if (callback != null) {
                                        callback.onError("Failed to import favourites: " + error);
                                    }
                                }
                            });
                        }
                        
                        @Override
                        public void onError(String error) {
                            if (callback != null) {
                                callback.onError("Failed to import other views: " + error);
                            }
                        }
                    });
                } catch (Exception e) {
                    if (callback != null) {
                        callback.onError("Database transaction failed: " + e.getMessage());
                    }
                } finally {
                    db.endTransaction();
                }
            }
            
            @Override
            public void onError(String error) {
                if (callback != null) {
                    callback.onError("Failed to import notes: " + error);
                }
            }
        });
    }
}
