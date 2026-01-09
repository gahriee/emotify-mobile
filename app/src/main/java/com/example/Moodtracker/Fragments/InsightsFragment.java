package com.example.Moodtracker.Fragments;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Activities.UserProfileActivity;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.databinding.FragmentInsightsBinding;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class InsightsFragment extends Fragment {
    private static final String TAG = "InsightsFragment";
    FragmentInsightsBinding binding;
    DbHandler dbHandler;
    FirebaseHandler firebaseHandler;
    GraphMood next;

    @Override 
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.binding = FragmentInsightsBinding.inflate(layoutInflater);
        this.dbHandler = new DbHandler(requireActivity());
        this.firebaseHandler = FirebaseHandler.getInstance(requireActivity());
        setUpTheme(new ThemesHandler().getAppTheme(getActivity()));
        
        // Set up profile icon click listeners
        this.binding.profileImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openUserProfile();
            }
        });
        
        this.binding.defaultImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openUserProfile();
            }
        });
        
        return this.binding.getRoot();
    }

    private void setUpTheme(AppTheme appTheme) {
        appTheme.getThemeColor();
        if (appTheme.isDark()) {

        }
    }

    @Override 
    public void onResume() {
        super.onResume();
        loadInsights();
    }
    
    private void loadInsights() {
        // Show loading state
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.insightsContent.setVisibility(View.GONE);
        binding.noDataView.setVisibility(View.GONE);
        
        // Check if user is logged in
        if (!AuthUtil.isLoggedIn()) {
            binding.progressBar.setVisibility(View.GONE);
            binding.noDataView.setVisibility(View.VISIBLE);
            binding.noDataMessage.setText(R.string.login_to_view_insights);
            return;
        }
        
        // Fetch notes from Firebase
        firebaseHandler.getAllNotes(new FirebaseHandler.FirestoreCallback<List<Notes>>() {
            @Override
            public void onSuccess(List<Notes> allNotes) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (allNotes == null || allNotes.isEmpty()) {
                    binding.noDataView.setVisibility(View.VISIBLE);
                    binding.noDataMessage.setText(R.string.no_data_for_insights);
                    return;
                }
                
                binding.insightsContent.setVisibility(View.VISIBLE);
                processInsightsData(allNotes);
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                binding.noDataView.setVisibility(View.VISIBLE);
                binding.noDataMessage.setText(R.string.error_loading_insights);
                Log.e(TAG, "Error loading insights: " + error);
                Toast.makeText(getContext(), "Error loading insights: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void processInsightsData(List<Notes> allNotes) {
        ArrayList<Notes> uniqueDates = new ArrayList<>();
        ArrayList<GraphMood> moodCounts = new ArrayList<>();
        
        // Group notes by unique dates
        for (int i = 0; i < allNotes.size(); i++) {
            Notes note = allNotes.get(i);
            if (uniqueDates.size() > 0) {
                boolean dateExists = false;
                for (int i2 = 0; i2 < uniqueDates.size(); i2++) {
                    if (uniqueDates.get(i2).getDate().equals(note.getDate())) {
                        dateExists = true;
                        break;
                    }
                }
                if (!dateExists) {
                    uniqueDates.add(note);
                }
            } else {
                uniqueDates.add(note);
            }
        }
        
        // Count occurrences of each mood (grouped by emoji)
        for (Notes note : allNotes) {
            // Get the emoji from the note, or use default
            String emoji = note.getEmoji();
            if (emoji == null || emoji.isEmpty()) {
                emoji = "😃"; // Default emoji
            }
            
            // Look for existing emoji in moodCounts
            GraphMood existingMood = null;
            for (GraphMood gm : moodCounts) {
                if (gm.getEmoji() != null && gm.getEmoji().equals(emoji)) {
                    gm.setCount(gm.getCount() + 1);
                    existingMood = gm;
                    break;
                }
            }
            
            // If emoji not found, add it
            if (existingMood == null) {
                GraphMood newMood = new GraphMood();
                newMood.setEmoji(emoji);
                newMood.setCount(1);
                moodCounts.add(newMood);
            }
        }
        
        // Update UI
        this.binding.entriesTv.setText(String.valueOf(allNotes.size()));
        this.binding.streakTv.setText(String.valueOf(uniqueDates.size()));
        this.binding.moodsTv.setText(String.valueOf(moodCounts.size()));
        setUpMoodBarChart(moodCounts);
    }

    
    public static class GraphMood {
        private int count;
        private String emoji;

        public GraphMood() {
            this.count = 1;
        }

        public int getCount() {
            return this.count;
        }

        public void setCount(int count) {
            this.count = count;
        }
        
        public String getEmoji() {
            return this.emoji;
        }
        
        public void setEmoji(String emoji) {
            this.emoji = emoji;
        }
    }

    private void setUpMoodBarChart(List<GraphMood> list) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        BarChart barChart = this.binding.emojiBarChart;
        
        for (int i = 0; i < list.size(); i++) {
            GraphMood mood = list.get(i);
            String emoji = mood.getEmoji();
            if (emoji == null || emoji.isEmpty()) {
                emoji = "😃"; // Default emoji
            }
            
            // Create a TextView to display the emoji
            TextView emojiTextView = new TextView(getContext());
            emojiTextView.setText(emoji);
            emojiTextView.setTextSize(30); // Large size for clarity
            emojiTextView.setTextColor(android.graphics.Color.BLACK);
            
            // Measure the TextView
            emojiTextView.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            emojiTextView.layout(0, 0, emojiTextView.getMeasuredWidth(), emojiTextView.getMeasuredHeight());
            
            // Create a bitmap from the TextView
            Bitmap emojiBitmap = Bitmap.createBitmap(
                emojiTextView.getMeasuredWidth(),
                emojiTextView.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888
            );
            
            Canvas canvas = new Canvas(emojiBitmap);
            emojiTextView.draw(canvas);
            
            // Add entry with position (i+1), count value, and emoji image
            entries.add(new BarEntry(i + 1, mood.getCount(), 
                new BitmapDrawable(getResources(), 
                    Bitmap.createScaledBitmap(emojiBitmap, 30, 30, true))));
        }
        
        // Set up chart axes
        XAxis xAxis = barChart.getXAxis();
        xAxis.setGranularity(1.0f);
        xAxis.setCenterAxisLabels(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        
        YAxis axisLeft = barChart.getAxisLeft();
        axisLeft.setDrawGridLines(false);
        axisLeft.setGranularity(1.0f);
        
        barChart.getAxisRight().setDrawGridLines(false);
        barChart.getAxisRight().setDrawAxisLine(false);
        barChart.getAxisRight().setEnabled(false);
        
        // Create and configure dataset
        BarDataSet barDataSet = new BarDataSet(entries, "");
        barDataSet.setDrawValues(false);
        barChart.setData(new BarData(barDataSet));
        barDataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        barDataSet.setValueTextColor(ViewCompat.MEASURED_STATE_MASK);
        barDataSet.setValueTextSize(16.0f);
        barChart.getDescription().setEnabled(false);
    }

    private void openUserProfile() {
        startActivity(new Intent(requireActivity(), UserProfileActivity.class));
    }
}
