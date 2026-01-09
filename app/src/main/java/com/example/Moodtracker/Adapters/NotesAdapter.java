package com.example.Moodtracker.Adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Moodtracker.Activities.PreviewNotesActivity;
import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Favourites;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.Entities.OtherViews;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.Utils.Utils;
import java.util.List;


public abstract class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.ViewHolder> {
    public static final String TAG = "NotesTAG";
    Activity activity;
    private final AppTheme appTheme;
    DbHandler dbHandler;
    FirebaseHandler firebaseHandler;
    List<Notes> notesList;
    List<OtherViews> otherViewsList;

    public abstract void onNoteDeleted();

    public NotesAdapter(List<Notes> list, AppTheme appTheme, Activity activity) {
        this.notesList = list;
        this.activity = activity;
        this.appTheme = appTheme;
        this.dbHandler = new DbHandler(activity);
        this.firebaseHandler = FirebaseHandler.getInstance(activity);
    }

    @Override 
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.notes_list_layout, viewGroup, false));
    }

    @Override 
    public void onBindViewHolder(ViewHolder viewHolder, @SuppressLint({"RecyclerView"}) final int i) {
        Notes notes = this.notesList.get(i);
        if (notes != null) {
            String title = notes.getTitle();
            if (title != null) {
                title = Html.fromHtml(title).toString();
                title.replaceAll("<.*?>", " ");
                title.replaceAll("&.*?;", "");
            }
            String desc = notes.getDesc();
            if (desc != null) {
                desc = Html.fromHtml(desc).toString().replaceAll("<.*?>", " ").replaceAll("&.*?;", "");
            }
            viewHolder.titleTv.setText(title);
            viewHolder.descTv.setText(desc);
            String[] split = notes.getDate().split("/");
            viewHolder.dayTv.setText(split[0].trim());
            TextView textView = viewHolder.monthTv;
            textView.setText("/" + split[1].trim() + "/");
            viewHolder.yearTv.setText(split[2].trim());
            viewHolder.timeTv.setText(notes.getTime());
            
            // Display emoji text if available, otherwise fallback to mood resource
            String emoji = notes.getEmoji();
            if (emoji != null && !emoji.isEmpty()) {
                // Remove the image resource and show emoji as text
                viewHolder.moodImg.setImageDrawable(null);
                viewHolder.moodImg.setBackgroundResource(R.drawable.round_bg);
                
                // Set emoji text
                viewHolder.moodImg.setContentDescription(emoji);
                viewHolder.moodEmojiText.setText(emoji);
                viewHolder.moodEmojiText.setVisibility(View.VISIBLE);
            } else {
                // Fallback to old mood resource if emoji is not available
                viewHolder.moodEmojiText.setVisibility(View.GONE);
                try {
                    viewHolder.moodImg.setImageResource(notes.getMood());
                } catch (Exception e) {
                    viewHolder.moodImg.setImageResource(R.drawable.m_exiting);
                }
            }
            
            int themeColor = this.appTheme.getThemeColor();
            Utils.setTint(viewHolder.imgsCountImg, themeColor, this.activity);
            Utils.setTint(viewHolder.audioCountImg, themeColor, this.activity);
        }
        
        viewHolder.itemView.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                NotesAdapter.this.goToPreViewActivityghh(i, view);
            }
        });
        
        // Get other views from SQLite (this will be replaced with Firebase in future updates)
        List<OtherViews> otherViewsWithId = this.dbHandler.getOtherViewsWithId(String.valueOf(notes.getId()));
        this.otherViewsList = otherViewsWithId;
        if (otherViewsWithId.size() > 0) {
            Log.d("NotesTAG", "otherViewListSize --> " + this.otherViewsList.size());
            int i2 = 0;
            int i3 = 0;
            for (int i4 = 0; i4 < this.otherViewsList.size(); i4++) {
                if (this.otherViewsList.get(i4).getRecordingName() != null) {
                    i3++;
                } else {
                    i2++;
                }
            }
            if (i2 > 0) {
                viewHolder.imgsCountTv.setText(String.valueOf(i2));
                viewHolder.imgsCountTv.setVisibility(View.VISIBLE);
                viewHolder.imgsCountImg.setVisibility(View.VISIBLE);
            }
            if (i3 > 0) {
                viewHolder.audioCountTv.setText(String.valueOf(i3));
                viewHolder.audioCountTv.setVisibility(View.VISIBLE);
                viewHolder.audioCountImg.setVisibility(View.VISIBLE);
            }
        }
        
        viewHolder.itemView.setOnLongClickListener(new View.OnLongClickListener() { 
            @Override 
            public final boolean onLongClick(View view) {
                return NotesAdapter.this.noteof(i, view);
            }
        });
    }

    public void goToPreViewActivityghh(int i, View view) {
        goToPreViewActivity(i);
    }

    public boolean noteof(final int i, View view) {
        new AlertDialog.Builder(this.activity)
            .setTitle(R.string.delete_confirmation)
            .setMessage(R.string.are_you_sure_you_want_to_delete_this_data)
            .setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { 
                @Override 
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    NotesAdapter.this.dialogInterfaceof(i, dialogInterface, i2);
                }
            })
            .setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { 
                @Override 
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    dialogInterface.dismiss();
                }
            })
            .show();
        return true;
    }

    public void dialogInterfaceof(int i, DialogInterface dialogInterface, int i2) {
        // Check if user is logged in
        if (!AuthUtil.isLoggedIn()) {
            Toast.makeText(activity, "Please log in to delete notes", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Delete from Firebase
        final String noteId = String.valueOf(this.notesList.get(i).getId());
        
        // Show a loading indicator if needed
        
        firebaseHandler.deleteNote(noteId, new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Note deleted successfully from Firebase
                Log.d(TAG, "Note deleted successfully from Firebase");
                
                // Also delete from local SQLite for backwards compatibility
                dbHandler.deleteNotes(noteId);
                
                // Delete associated other views
                for (OtherViews otherView : otherViewsList) {
                    dbHandler.deleteOtherViews(String.valueOf(otherView.getViewId()));
                }
                
                // Delete from favorites if it exists
                List<Favourites> favWithNoteId = dbHandler.getFavWithNoteId(noteId);
                if (favWithNoteId.size() > 0) {
                    dbHandler.deleteFav(String.valueOf(favWithNoteId.get(0).getId()));
                }
                
                // Notify that the note was deleted
                onNoteDeleted();
            }
            
            @Override
            public void onError(String error) {
                Log.e(TAG, "Error deleting note: " + error);
                Toast.makeText(activity, "Error deleting note: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToPreViewActivity(int i) {
        Intent intent = new Intent(this.activity, (Class<?>) PreviewNotesActivity.class);
        intent.putExtra("notesId", String.valueOf(this.notesList.get(i).getId()));
        intent.putExtra("position", i);
        this.activity.startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
    }

    @Override 
    public int getItemCount() {
        return this.notesList.size();
    }

    
    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView audioCountImg;
        TextView audioCountTv;
        TextView dayTv;
        TextView descTv;
        RecyclerView imgRecyclerView;
        ImageView imgsCountImg;
        TextView imgsCountTv;
        TextView monthTv;
        ImageView moodImg;
        RecyclerView recordingsRecyclerView;
        TextView timeTv;
        TextView titleTv;
        TextView yearTv;
        TextView moodEmojiText;

        public ViewHolder(View view) {
            super(view);
            this.titleTv = (TextView) view.findViewById(R.id.titleTv);
            this.descTv = (TextView) view.findViewById(R.id.descriptionTv);
            this.imgRecyclerView = (RecyclerView) view.findViewById(R.id.imgListRecyclerView);
            this.dayTv = (TextView) view.findViewById(R.id.dayTv);
            this.monthTv = (TextView) view.findViewById(R.id.monthTv);
            this.yearTv = (TextView) view.findViewById(R.id.yearTv);
            this.timeTv = (TextView) view.findViewById(R.id.timeTv);
            this.moodImg = (ImageView) view.findViewById(R.id.moodIV);
            this.recordingsRecyclerView = (RecyclerView) view.findViewById(R.id.recordingListRecyclerView);
            this.imgsCountTv = (TextView) view.findViewById(R.id.imgsCountTv);
            this.audioCountTv = (TextView) view.findViewById(R.id.audioCountTv);
            this.imgsCountImg = (ImageView) view.findViewById(R.id.imgsCountImg);
            this.audioCountImg = (ImageView) view.findViewById(R.id.audioCountImg);
            this.moodEmojiText = (TextView) view.findViewById(R.id.moodEmojiText);
        }
    }
}