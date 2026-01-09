package com.example.Moodtracker.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;


public abstract class ThemeSelectorAdapter extends RecyclerView.Adapter<ThemeSelectorAdapter.ViewHolder> {
    private int checkedPosition;
    private final Activity context;
    private int lastPosition = -1;
    private ArrayList<AppTheme> themes;

    public abstract void onThemeItemSelected(AppTheme appTheme);

    public ThemeSelectorAdapter(Activity activity, ArrayList<AppTheme> arrayList, int i) {
        this.context = activity;
        this.themes = arrayList;
        this.checkedPosition = i;
    }

    public void setThemes(ArrayList<AppTheme> arrayList) {
        new ArrayList();
        this.themes = arrayList;
        notifyDataSetChanged();
    }

    @Override 
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.theme_selector_item, viewGroup, false));
    }

    @Override 
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        viewHolder.bind(this.themes.get(i));
        setAnimation(viewHolder.itemView, i);
    }

    @Override 
    public int getItemCount() {
        return this.themes.size();
    }

    private void setAnimation(View view, int i) {
        if (i > this.lastPosition) {
            Activity activity = this.context;
            Animation loadAnimation = AnimationUtils.loadAnimation(activity, R.anim.right_slider_animation);
            view.startAnimation(loadAnimation);
            this.lastPosition = i;
        }
    }

    
    public class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView introImg;

        public ViewHolder(View view) {
            super(view);
            this.cardView = (MaterialCardView) view.findViewById(R.id.cardView);
            this.introImg = (ImageView) view.findViewById(R.id.introImg);
        }

        void bind(final AppTheme appTheme) {
            if (ThemeSelectorAdapter.this.checkedPosition != -1) {
                if (ThemeSelectorAdapter.this.checkedPosition == getAdapterPosition()) {
                    this.cardView.setStrokeWidth(5);
                    this.cardView.setStrokeColor(ContextCompat.getColor(ThemeSelectorAdapter.this.context, appTheme.getThemeColor()));
                } else {
                    this.cardView.setStrokeWidth(0);
                }
            } else {
                this.cardView.setStrokeWidth(0);
            }
            if (appTheme.getBannerImg() != 0) {
                this.introImg.setImageResource(appTheme.getBannerImg());
            } else if (appTheme.getBgImg() != 0) {
                this.introImg.setImageResource(appTheme.getBgImg());
            }
            this.itemView.setOnClickListener(new View.OnClickListener() { 
                @Override 
                public final void onClick(View view) {
                    ViewHolder.this.appThemefg(11, appTheme, view);
                }
            });
        }

        public void appThemefg(int i, AppTheme appTheme, View view) {
            this.cardView.setStrokeWidth(i);
            if (ThemeSelectorAdapter.this.checkedPosition != getAdapterPosition()) {
                ThemeSelectorAdapter themeSelectorAdapter = ThemeSelectorAdapter.this;
                themeSelectorAdapter.notifyItemChanged(themeSelectorAdapter.checkedPosition);
                ThemeSelectorAdapter.this.checkedPosition = getAdapterPosition();
            }
            ThemeSelectorAdapter.this.onThemeItemSelected(appTheme);
        }
    }

    public AppTheme getSelectedTheme() {
        int i = this.checkedPosition;
        if (i != -1) {
            return this.themes.get(i);
        }
        return null;
    }
}
