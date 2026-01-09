package com.example.Moodtracker.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Moodtracker.R;
import com.skydoves.balloon.Balloon;


public abstract class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {
    private static final String TAG = "MoodAdapter";
    Context context;
    Balloon dialog;
    ImageView emojiIV;
    int[] moodImages;

    public abstract void onMoodSelected(int i);

    public MoodAdapter(int[] iArr, Context context, Balloon balloon, ImageView imageView) {
        this.moodImages = iArr;
        this.context = context;
        this.dialog = balloon;
        this.emojiIV = imageView;
    }

    @NonNull
    @Override 
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MoodViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.mood_list_item, viewGroup, false));
    }

    @Override 
    public void onBindViewHolder(@NonNull MoodViewHolder moodViewHolder, @SuppressLint({"RecyclerView"}) final int i) {
        try {
            // Check array bounds to prevent IndexOutOfBoundsException
            if (i >= 0 && i < moodImages.length) {
                moodViewHolder.moodImage.setImageResource(this.moodImages[i]);
                moodViewHolder.moodImage.setOnClickListener(new View.OnClickListener() { 
                    @Override 
                    public void onClick(View view) {
                        try {
                            // Set the selected mood image
                            if (emojiIV != null) {
                                emojiIV.setImageResource(moodImages[i]);
                            }
                            
                            // Call the abstract method
                            onMoodSelected(moodImages[i]);
                            
                            // Dismiss the dialog safely
                            if (dialog != null) {
                                dialog.dismiss();
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error in onClick: " + e.getMessage());
                            e.printStackTrace();
                        }
                    }
                });
            } else {
                Log.e(TAG, "Index out of bounds in onBindViewHolder: " + i + ", array length: " + moodImages.length);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onBindViewHolder: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override 
    public int getItemCount() {
        return moodImages != null ? moodImages.length : 0;
    }

    
    public static class MoodViewHolder extends RecyclerView.ViewHolder {
        ImageView moodImage;

        public MoodViewHolder(View view) {
            super(view);
            this.moodImage = view.findViewById(R.id.moodImageView);
        }
    }
}