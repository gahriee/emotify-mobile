package com.example.Moodtracker.Fragments;

import android.content.Intent;
import android.database.sqlite.SQLiteBlobTooBigException;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.Moodtracker.Activities.MainActivity;
import com.example.Moodtracker.Activities.UserInformationActivity;
import com.example.Moodtracker.Activities.UserProfileActivity;
import com.example.Moodtracker.Adapters.NotesAdapter;
import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.Utils.FeedbackDialog;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.FragmentHomeBinding;
import java.util.ArrayList;
import java.util.List;


public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    NotesAdapter adapter;
    FragmentHomeBinding binding;
    FirebaseHandler firebaseHandler;
    DbHandler db;
    List<Notes> list;
    AppTheme theme;

    @Override 
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.binding = FragmentHomeBinding.inflate(layoutInflater);
        this.db = new DbHandler(requireContext());
        this.firebaseHandler = FirebaseHandler.getInstance(requireContext());
        AppTheme appTheme = new ThemesHandler().getAppTheme(getActivity());
        this.theme = appTheme;
        setSelectedTheme(appTheme);
        this.binding.defaultImg.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                HomeFragment.this.openUserProfile(view);
            }
        });
        this.binding.profileImageView.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                HomeFragment.this.openUserProfile(view);
            }
        });
        return this.binding.getRoot();
    }

    public void openUserProfile(View view) {
        startActivity(new Intent(requireActivity(), UserProfileActivity.class));
    }

    private void setSelectedTheme(AppTheme appTheme) {
        if (appTheme.getBannerImg() != 0) {
            this.binding.bannerImg.setImageResource(appTheme.getBannerImg());
        }
    }

    @Override 
    public void onResume() {
        super.onResume();
        try {
            getData();
        } catch (Exception e) {
            Log.e(TAG, "Error getting data", e);
            Toast.makeText(getActivity(), getResources().getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
        }
    }

    public void getData() {
        MainActivity mainActivity = (MainActivity) requireActivity();
        binding.startNewNoteTv.setVisibility(View.GONE);
        
        // Check if user is logged in
        if (!AuthUtil.isLoggedIn()) {
            binding.startNewNoteTv.setVisibility(View.VISIBLE);
            binding.notesListRecyclerView.setVisibility(View.GONE);
            
            // Find the TextView inside the LinearLayout
            TextView messageTextView = (TextView) binding.startNewNoteTv.getChildAt(1);
            if (messageTextView != null) {
                messageTextView.setText(R.string.login_to_view_notes);
            }
            
            return;
        }
        
        // Show loading indicator
        binding.progressBar.setVisibility(View.VISIBLE);
        
        // Get notes from Firebase instead of SQLite
        firebaseHandler.getAllNotes(new FirebaseHandler.FirestoreCallback<List<Notes>>() {
            @Override
            public void onSuccess(List<Notes> allNotes) {
                binding.progressBar.setVisibility(View.GONE);
                list = allNotes;
                
                if (allNotes != null && allNotes.size() > 0) {
                    initRecyclerView();
                    if (list.size() % 2 == 0 && !AppInformationUtils.isRated(getContext()) && mainActivity.visited) {
                        new FeedbackDialog(getContext()).show();
                    }
                } else {
                    binding.startNewNoteTv.setVisibility(View.VISIBLE);
                    binding.notesListRecyclerView.setVisibility(View.GONE);
                }
                
                setUpUserInformation();
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Error fetching notes: " + error);
                Toast.makeText(getActivity(), "Error loading notes: " + error, Toast.LENGTH_SHORT).show();
                binding.startNewNoteTv.setVisibility(View.VISIBLE);
                binding.notesListRecyclerView.setVisibility(View.GONE);
                setUpUserInformation();
            }
        });
    }

    private void setUpUserInformation() {
        Bitmap userPicInformation = AppInformationUtils.getUserPicInformation(requireActivity());
        if (userPicInformation != null) {
            this.binding.profileImageView.setImageBitmap(userPicInformation);
            this.binding.defaultImg.setVisibility(View.GONE);
            this.binding.profileImageView.setVisibility(View.VISIBLE);
        } else {
            this.binding.defaultImg.setVisibility(View.VISIBLE);
            this.binding.profileImageView.setVisibility(View.GONE);
        }
        String str = AppInformationUtils.getUserNameAndPasswordInformation(requireActivity())[0];
        if (str.isEmpty()) {
            return;
        }
        this.binding.hiUserTV.setText(str);
    }

    private void initRecyclerView() {
        this.binding.startNewNoteTv.setVisibility(View.GONE);
        this.binding.notesListRecyclerView.setVisibility(View.VISIBLE);
        this.adapter = new NotesAdapter(this.list, this.theme, requireActivity()) { 
            @Override 
            public void onNoteDeleted() {
                HomeFragment.this.getData();
            }
        };
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(requireContext());
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        this.binding.notesListRecyclerView.setLayoutManager(linearLayoutManager);
        this.binding.notesListRecyclerView.setAdapter(this.adapter);
    }

    private void searchNotes(String query) {
        if (!AuthUtil.isLoggedIn()) {
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        
        firebaseHandler.getAllNotes(new FirebaseHandler.FirestoreCallback<List<Notes>>() {
            @Override
            public void onSuccess(List<Notes> allNotes) {
                binding.progressBar.setVisibility(View.GONE);
                
                ArrayList<Notes> filteredList = new ArrayList<>();
                
                if (allNotes != null) {
                    for (Notes note : allNotes) {
                        String title = note.getTitle();
                        String desc = note.getDesc();
                        if ((title != null && title.contains(query)) || 
                            (desc != null && desc.contains(query))) {
                            filteredList.add(note);
                        }
                    }
                }
                
                if (filteredList.size() > 0) {
                    adapter = new NotesAdapter(filteredList, theme, getActivity()) { 
                        @Override 
                        public void onNoteDeleted() {
                            HomeFragment.this.getData();
                        }
                    };
                    LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
                    linearLayoutManager.setReverseLayout(true);
                    linearLayoutManager.setStackFromEnd(true);
                    binding.notesListRecyclerView.setLayoutManager(linearLayoutManager);
                    binding.notesListRecyclerView.setAdapter(adapter);
                    binding.notesListRecyclerView.setVisibility(View.VISIBLE);
                    binding.startNewNoteTv.setVisibility(View.GONE);
                } else {
                    binding.notesListRecyclerView.setVisibility(View.GONE);
                    binding.startNewNoteTv.setVisibility(View.VISIBLE);
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Error searching notes: " + error);
                Toast.makeText(getActivity(), "Error searching notes: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
