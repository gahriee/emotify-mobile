package com.example.Moodtracker.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Moodtracker.Models.Emotion;
import com.example.Moodtracker.R;

import java.util.List;

public class EmojiGridAdapter extends RecyclerView.Adapter<EmojiGridAdapter.EmojiViewHolder> {
    private static final String TAG = "EmojiGridAdapter";
    private final List<Emotion> emotions;
    private final Context context;
    private final OnEmojiSelectedListener listener;

    public interface OnEmojiSelectedListener {
        void onEmojiSelected(Emotion emotion);
    }

    public EmojiGridAdapter(Context context, List<Emotion> emotions, OnEmojiSelectedListener listener) {
        this.context = context;
        this.emotions = emotions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmojiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.emoji_grid_item, parent, false);
        return new EmojiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmojiViewHolder holder, int position) {
        try {
            if (position >= 0 && position < emotions.size()) {
                Emotion emotion = emotions.get(position);
                
                // Log detailed info about the emoji
                Log.d(TAG, "Binding emotion at position " + position + ": " +
                          "id=" + emotion.getId() + 
                          ", description=" + emotion.getDescription() + 
                          ", icon=" + emotion.getIcon() + 
                          ", resourceId=" + emotion.getResourceId());
                
                // Set the emoji text
                if (emotion.getIcon() != null && !emotion.getIcon().isEmpty()) {
                    holder.emojiText.setText(emotion.getIcon());
                    
                    // Log the exact text being set
                    Log.d(TAG, "Setting emoji text: '" + emotion.getIcon() + "'");
                } else {
                    holder.emojiText.setText("😶"); // Default emoji if none provided
                    Log.d(TAG, "Using default emoji (no icon provided)");
                }
                
                // Set the description
                if (emotion.getDescription() != null && !emotion.getDescription().isEmpty()) {
                    holder.emojiDescription.setText(emotion.getDescription());
                    holder.emojiDescription.setVisibility(View.VISIBLE);
                } else {
                    holder.emojiDescription.setText("Emoji");
                    holder.emojiDescription.setVisibility(View.VISIBLE);
                }
                
                // Ensure visibility of the card
                holder.itemView.setVisibility(View.VISIBLE);
                
                // Set click listener with detailed logging
                holder.itemView.setOnClickListener(v -> {
                    Log.d(TAG, "Emoji clicked: " + emotion.getIcon() + " (" + emotion.getDescription() + ")");
                    if (listener != null) {
                        listener.onEmojiSelected(emotion);
                    } else {
                        Log.e(TAG, "Listener is null for emoji click");
                    }
                });
            } else {
                Log.e(TAG, "Invalid position: " + position + ", emotions size: " + 
                          (emotions != null ? emotions.size() : "null"));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error binding emoji at position " + position + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        int size = emotions != null ? emotions.size() : 0;
        Log.d(TAG, "getItemCount() returning: " + size);
        return size;
    }

    static class EmojiViewHolder extends RecyclerView.ViewHolder {
        TextView emojiText;
        TextView emojiDescription;

        EmojiViewHolder(View itemView) {
            super(itemView);
            emojiText = itemView.findViewById(R.id.emojiText);
            emojiDescription = itemView.findViewById(R.id.emojiDescription);
        }
    }
} 