package com.example.Moodtracker.Fragments;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Moodtracker.Activities.FavouritesActivity;
import com.example.Moodtracker.Activities.MainActivity;
import com.example.Moodtracker.Activities.PasswordOptionsActivity;
import com.example.Moodtracker.Activities.UserInformationActivity;
import com.example.Moodtracker.Activities.UserProfileActivity;
import com.example.Moodtracker.Adapters.ThemeSelectorAdapter;
import com.example.Moodtracker.DatabaseClasses.FirebaseHandler;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.AuthUtil;
import com.example.Moodtracker.Utils.FirebaseUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.FragmentSettingsBinding;
import java.util.ArrayList;
import java.util.Arrays;


public class SettingsFragment extends Fragment {
    private ThemeSelectorAdapter adapter;
    FragmentSettingsBinding binding;
    private final ThemesHandler handler = new ThemesHandler();
    private static final String TAG = "SettingsFragment";

    @Override 
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        FragmentSettingsBinding inflate = FragmentSettingsBinding.inflate(layoutInflater);
        this.binding = inflate;
        inflate.userProfileArea.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                SettingsFragment.this.openUserProfile();
            }
        });


        this.binding.lockArea.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                SettingsFragment.this.rejetcpass(view);
            }
        });
        this.binding.favouritesArea.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                SettingsFragment.this.codere(view);
            }
        });
        
        // Add cloud sync options
        this.binding.cloudSyncArea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                syncToCloud();
            }
        });
        
        this.binding.cloudImportArea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                importFromCloud();
            }
        });
        
        setUpTheme(new ThemesHandler().getAppTheme(getActivity()));
        setUpThemesRecycler();
        return this.binding.getRoot();
    }

    public void rejetcpass(View view) {
        getActivity().startActivityForResult(new Intent(requireActivity(), (Class<?>) PasswordOptionsActivity.class), Utils.PASSWORD_REJECT_CODE);
    }

    public void codere(View view) {
        getActivity().startActivityForResult(new Intent(requireActivity(), (Class<?>) FavouritesActivity.class), Utils.PASSWORD_REJECT_CODE);
    }
    
    /**
     * Open user profile activity
     */
    public void openUserProfile() {
        startActivity(new Intent(getActivity(), UserProfileActivity.class));
    }
    
    /**
     * Sync local data to Firebase cloud
     */
    public void syncToCloud() {
        if (!AuthUtil.isLoggedIn()) {
            Toast.makeText(getContext(), "Please log in to use cloud sync", Toast.LENGTH_SHORT).show();
            openUserProfile();
            return;
        }
        
        Toast.makeText(getContext(), "Syncing data to cloud...", Toast.LENGTH_SHORT).show();
        
        FirebaseUtil.syncToFirestore(getContext(), new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "Data synced to cloud successfully", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                Log.d(TAG, "Data synced to Firebase successfully");
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "Error syncing data: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                }
                Log.e(TAG, "Error syncing data to Firebase: " + error);
            }
        });
    }
    
    /**
     * Import data from Firebase cloud to local database
     */
    public void importFromCloud() {
        if (!AuthUtil.isLoggedIn()) {
            Toast.makeText(getContext(), "Please log in to use cloud sync", Toast.LENGTH_SHORT).show();
            openUserProfile();
            return;
        }
        
        Toast.makeText(getContext(), "Importing data from cloud...", Toast.LENGTH_SHORT).show();
        
        FirebaseUtil.importFromFirestore(getContext(), new FirebaseHandler.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "Data imported from cloud successfully", Toast.LENGTH_SHORT).show();
                            // Restart activity to refresh data
                            Intent intent = new Intent(getContext(), MainActivity.class);
                            startActivity(intent);
                            getActivity().finish();
                        }
                    });
                }
                Log.d(TAG, "Data imported from Firebase successfully");
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "Error importing data: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                }
                Log.e(TAG, "Error importing data from Firebase: " + error);
            }
        });
    }

    private void setUpThemesRecycler() {
        this.adapter = new ThemeSelectorAdapter(getActivity(), new ArrayList(Arrays.asList(ThemesHandler.themes)), this.handler.getAppThemeIndex(getActivity())) { 
            @Override
            public void onThemeItemSelected(AppTheme appTheme) {
                SettingsFragment.this.handler.setAppTheme(SettingsFragment.this.adapter.getSelectedTheme(), SettingsFragment.this.getActivity());
                SettingsFragment.this.startActivity(new Intent(SettingsFragment.this.getContext(), (Class<?>) MainActivity.class));
                SettingsFragment.this.getActivity().finishAffinity();
            }
        };
        this.binding.themesRecycler.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.HORIZONTAL, false));
        this.binding.themesRecycler.setAdapter(this.adapter);
    }

    private void setUpTheme(AppTheme appTheme) {
        if (appTheme.isDark()) {

            FragmentSettingsBinding fragmentSettingsBinding = this.binding;
            setUpWhiteSkin(fragmentSettingsBinding.themesSetting, fragmentSettingsBinding.userProfileArea, fragmentSettingsBinding.favouritesArea, 
                          fragmentSettingsBinding.lockArea,
                          fragmentSettingsBinding.cloudSyncArea, fragmentSettingsBinding.cloudImportArea);
        }
    }

    private void setUpWhiteSkin(LinearLayout... linearLayoutArr) {
        for (LinearLayout linearLayout : linearLayoutArr) {
            int childCount = linearLayout.getChildCount();
            Utils.setTint((ImageView) linearLayout.getChildAt(0), R.color.white, getActivity());
            if (childCount > 2) {
                if (childCount == 3) {
                    Utils.setTint((ImageView) linearLayout.getChildAt(2), R.color.white, getActivity());
                } else if (childCount == 4) {
                    Utils.setTint((ImageView) linearLayout.getChildAt(3), R.color.white, getActivity());
                }
            }
        }
        for (int i = 1; i < this.binding.mainLayout.getChildCount(); i++) {
            ((LinearLayout) this.binding.mainLayout.getChildAt(i)).setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.transparent_color)));
        }
    }

    @Override 
    public void onResume() {
        super.onResume();
        updateLoginStatus();
    }
    
    /**
     * Update the login status display
     */
    private void updateLoginStatus() {
        TextView loginStatus = this.binding.userLoginStatus;
        if (AuthUtil.isLoggedIn()) {
            loginStatus.setText("Logged in");
            loginStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.app_primary_color));
        } else {
            loginStatus.setText("Not logged in");
            loginStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.blackoff));
        }
    }
}