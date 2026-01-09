package com.example.Moodtracker.Adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Models.TextEditorIcon;
import java.util.List;


public class TextEditingRecyclerAdapter extends RecyclerView.Adapter<TextEditingRecyclerAdapter.ViewHolder> {
    List<TextEditorIcon> textEditorIconList;

    
    public interface TextEditorListener {
        void onTextEditorIconClicked();
    }

    public TextEditingRecyclerAdapter(List<TextEditorIcon> list) {
        this.textEditorIconList = list;
    }

    @Override 
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.text_editing_recycler_item, viewGroup, false));
    }

    @Override 
    public void onBindViewHolder(ViewHolder viewHolder, @SuppressLint("RecyclerView") final int i) {
        viewHolder.imgTextEditor.setImageResource(this.textEditorIconList.get(i).getImgResource());
        viewHolder.imgTextEditor.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                TextEditingRecyclerAdapter.this.textEditorIconListk(i, view);
            }
        });
    }

    public void textEditorIconListk(int i, View view) {
        this.textEditorIconList.get(i).getListener().onTextEditorIconClicked();
    }

    @Override 
    public int getItemCount() {
        return this.textEditorIconList.size();
    }

    
    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgTextEditor;

        public ViewHolder(View view) {
            super(view);
            this.imgTextEditor = (ImageView) view.findViewById(R.id.imgTextEditor);
        }
    }
}
