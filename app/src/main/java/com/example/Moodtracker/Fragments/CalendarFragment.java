package com.example.Moodtracker.Fragments;

import android.content.Intent;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.RelativeLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.Moodtracker.Adapters.NotesAdapter;

import com.example.Moodtracker.Activities.UserProfileActivity;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.Utils.CustomMonthView;
import com.example.Moodtracker.databinding.FragmentCalendarBinding;
import com.haibin.calendarview.CalendarView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


public class CalendarFragment extends Fragment {
    private static final String TAG = "CalendarFragment";
    NotesAdapter adapter;
    List<Notes> allNotesList;
    FragmentCalendarBinding binding;
    FirebaseHandler firebaseHandler;
    DbHandler f147db;
    DataChangeLisntener lisntener;
    List<Notes> notesList;
    private int themeColor;

    
    public interface DataChangeLisntener {
        void onDateChanged(String str);
    }

    public CalendarFragment(DataChangeLisntener dataChangeLisntener) {
        this.lisntener = dataChangeLisntener;
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.binding = FragmentCalendarBinding.inflate(layoutInflater);
        this.f147db = new DbHandler(requireContext());
        this.firebaseHandler = FirebaseHandler.getInstance(requireContext());
        AppTheme appTheme = new ThemesHandler().getAppTheme(getActivity());
        this.themeColor = appTheme.getThemeColor();
        setTheme(appTheme);
        if (appTheme.isDark()) {
            this.binding.calendarView.setWeeColor(android.R.color.transparent, -1);
        }
        this.binding.calendarView.setMonthView(CustomMonthView.class);
        int i = (int) (getResources().getDisplayMetrics().density * 10.0f);
        ShapeDrawable shapeDrawable = new ShapeDrawable(new OvalShape());
        shapeDrawable.setIntrinsicHeight(i);
        shapeDrawable.setIntrinsicWidth(i);
        shapeDrawable.getPaint().setColor(getResources().getColor(R.color.black));
        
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

    private void setTheme(AppTheme appTheme) {
        if (appTheme.isDark()) {

        }
    }

    void setCurrentDate() {
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(1);
        int i2 = calendar.get(5);
        getDataOnSpecificDate(i2 + "/" + (calendar.get(2) + 1) + "/" + i);
    }

    void getDataOnSpecificDate(final String dateStr) {
        AppTheme appTheme = new ThemesHandler().getAppTheme(getActivity());
        this.lisntener.onDateChanged(dateStr);
        
        // Show loading indicator
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyDateTV.setVisibility(View.GONE);
        binding.dateRecyclerView.setVisibility(View.GONE);
        
        // Check if user is logged in
        if (!AuthUtil.isLoggedIn()) {
            binding.progressBar.setVisibility(View.GONE);
            binding.emptyDateTV.setVisibility(View.VISIBLE);
            
            // Find the TextView in the RelativeLayout and update its text
            TextView textView = binding.emptyDateTV.findViewById(R.id.textView);
            if (textView != null) {
                textView.setText(R.string.login_to_view_calendar);
            }
            
            return;
        }
        
        // Get notes from Firebase
        firebaseHandler.getAllNotes(new FirebaseHandler.FirestoreCallback<List<Notes>>() {
            @Override
            public void onSuccess(List<Notes> allNotes) {
                binding.progressBar.setVisibility(View.GONE);
                
                // Filter notes for the selected date
                notesList = new ArrayList<>();
                if (allNotes != null) {
                    for (Notes note : allNotes) {
                        if (note.getDate() != null && note.getDate().equals(dateStr)) {
                            notesList.add(note);
                        }
                    }
                }
                
                if (notesList.size() > 0) {
                    binding.dateRecyclerView.setVisibility(View.VISIBLE);
                    binding.emptyDateTV.setVisibility(View.GONE);
                    adapter = new NotesAdapter(notesList, appTheme, requireActivity()) {
                        @Override
                        public void onNoteDeleted() {
                            CalendarFragment.this.getDataOnSpecificDate(dateStr);
                        }
                    };
                    LinearLayoutManager linearLayoutManager = new LinearLayoutManager(requireContext());
                    linearLayoutManager.setReverseLayout(true);
                    linearLayoutManager.setStackFromEnd(true);
                    binding.dateRecyclerView.setLayoutManager(linearLayoutManager);
                    binding.dateRecyclerView.setAdapter(adapter);
                } else {
                    binding.dateRecyclerView.setVisibility(View.GONE);
                    binding.emptyDateTV.setVisibility(View.VISIBLE);
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyDateTV.setVisibility(View.VISIBLE);
                binding.dateRecyclerView.setVisibility(View.GONE);
                Log.e(TAG, "Error fetching notes: " + error);
                Toast.makeText(getContext(), "Error loading notes: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    void initViews() {
        this.binding.calendarView.setOnCalendarSelectListener(new CalendarView.OnCalendarSelectListener() {
            @Override
            public void onCalendarOutOfRange(com.haibin.calendarview.Calendar calendar) {
            }

            @Override
            public void onCalendarSelect(com.haibin.calendarview.Calendar calendar, boolean z) {
                int day = calendar.getDay();
                int month = calendar.getMonth();
                int year = calendar.getYear();
                CalendarFragment calendarFragment = CalendarFragment.this;
                calendarFragment.getDataOnSpecificDate(day + "/" + month + "/" + year);
            }
        });
        
        // Show loading indicator while loading calendar markers
        binding.progressBar.setVisibility(View.VISIBLE);
        
        // Get all notes from Firebase to mark dates in calendar
        firebaseHandler.getAllNotes(new FirebaseHandler.FirestoreCallback<List<Notes>>() {
            @Override
            public void onSuccess(List<Notes> notes) {
                binding.progressBar.setVisibility(View.GONE);
                allNotesList = notes;
                
                if (notes != null) {
                    for (Notes note : notes) {
                        if (note.getDate() != null) {
                            try {
                                String[] split = note.getDate().split("/");
                                int day = Integer.parseInt(split[0]);
                                int month = Integer.parseInt(split[1]);
                                int year = Integer.parseInt(split[2]);
                                
                                com.haibin.calendarview.Calendar calendar = new com.haibin.calendarview.Calendar();
                                calendar.setDay(day);
                                calendar.setMonth(month);
                                calendar.setYear(year);
                                binding.calendarView.addSchemeDate(calendar);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing date: " + note.getDate(), e);
                            }
                        }
                    }
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Error loading calendar dates: " + error);
                Toast.makeText(getContext(), "Error loading calendar: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        setCurrentDate();
        initViews();
    }

    private void openUserProfile() {
        startActivity(new Intent(requireActivity(), UserProfileActivity.class));
    }
}
