package com.example.Moodtracker.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Moodtracker.Models.Emotion;
import com.example.Moodtracker.R;
import com.skydoves.balloon.Balloon;

import java.util.List;

public abstract class EmotionAdapter extends RecyclerView.Adapter<EmotionAdapter.EmotionViewHolder> {
    private final List<Emotion> emotions;
    private final Context context;
    private final Balloon dialog;
    private final ImageView selectedEmotionIV;

    public abstract void onEmotionSelected(Emotion emotion);

    public EmotionAdapter(List<Emotion> emotions, Context context, Balloon balloon, ImageView selectedEmotionIV) {
        this.emotions = emotions;
        this.context = context;
        this.dialog = balloon;
        this.selectedEmotionIV = selectedEmotionIV;
    }

    @NonNull
    @Override
    public EmotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        try {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.emotion_list_item, parent, false);
            return new EmotionViewHolder(view);
        } catch (Exception e) {
            Log.e("EmotionAdapter", "Error in onCreateViewHolder: " + e.getMessage());
            e.printStackTrace();
            // Create an empty view as fallback
            View emptyView = new View(parent.getContext());
            return new EmotionViewHolder(emptyView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull EmotionViewHolder holder, @SuppressLint("RecyclerView") final int position) {
        try {
            // Check if holder and its views are valid
            if (holder == null || holder.emojiText == null) {
                Log.e("EmotionAdapter", "Holder or emojiText is null");
                return;
            }
            
            // Check if position is valid
            if (position < 0 || position >= emotions.size() || emotions.get(position) == null) {
                Log.e("EmotionAdapter", "Invalid position or emotion: " + position);
                return;
            }
            
            Emotion emotion = emotions.get(position);
            
            // Log the emotion details for debugging
            Log.d("EmotionAdapter", "Binding emotion at position " + position + 
                  ": description=" + emotion.getDescription() + 
                  ", icon=" + emotion.getIcon());
            
            // Set the emoji text
            if (emotion.getIcon() != null && !emotion.getIcon().isEmpty()) {
                // Configure the emoji text view
                holder.emojiText.setText(emotion.getIcon());
                holder.emojiText.setVisibility(View.VISIBLE);
                holder.emojiText.setTextSize(28); // Larger text size for emoji
                holder.emojiText.setIncludeFontPadding(false); // Remove extra padding
                
                // Add a background for better visibility
                holder.itemView.setBackgroundResource(android.R.drawable.btn_default);
                
                // Add a debug toast to verify the emoji is being set
                Toast.makeText(context, "Setting emoji: " + emotion.getIcon(), Toast.LENGTH_SHORT).show();
                
                // Add description text below the emoji if available
                if (holder.descriptionText != null && emotion.getDescription() != null) {
                    holder.descriptionText.setText(emotion.getDescription());
                    holder.descriptionText.setVisibility(View.VISIBLE);
                }
            } else {
                holder.emojiText.setVisibility(View.GONE);
                if (holder.descriptionText != null) {
                    holder.descriptionText.setVisibility(View.GONE);
                }
            }
            
            // Set click listener
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        // Check if position is still valid
                        if (position < 0 || position >= emotions.size()) {
                            Log.e("EmotionAdapter", "Invalid position in onClick: " + position);
                            return;
                        }
                        
                        Emotion selectedEmotion = emotions.get(position);
                        
                        // Log the selected emotion for debugging
                        Log.d("EmotionAdapter", "Selected emotion: " + 
                              selectedEmotion.getDescription() + " with icon: " + 
                              selectedEmotion.getIcon());
                        
                        // Update the selected emotion image view with the emoji text
                        if (selectedEmotionIV != null) {
                            selectedEmotionIV.setTag(selectedEmotion);
                            
                            // Display a toast to confirm selection
                            Toast.makeText(context, 
                                "Selected: " + selectedEmotion.getDescription() + " " + selectedEmotion.getIcon(), 
                                Toast.LENGTH_SHORT).show();
                        }
                        
                        // Call the abstract method to handle the selection
                        onEmotionSelected(selectedEmotion);
                        
                        // Dismiss the dialog safely
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                    } catch (Exception e) {
                        Log.e("EmotionAdapter", "Error in onClick: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            Log.e("EmotionAdapter", "Error in onBindViewHolder: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return emotions != null ? emotions.size() : 0;
    }

    static class EmotionViewHolder extends RecyclerView.ViewHolder {
        TextView emojiText;
        TextView descriptionText;

        EmotionViewHolder(View itemView) {
            super(itemView);
            try {
                emojiText = itemView.findViewById(R.id.emojiTextView);
                descriptionText = itemView.findViewById(R.id.descriptionTextView);
            } catch (Exception e) {
                Log.e("EmotionAdapter", "Error finding views: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
} 