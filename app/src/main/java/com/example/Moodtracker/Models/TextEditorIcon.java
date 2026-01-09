package com.example.Moodtracker.Models;

import com.example.Moodtracker.Adapters.TextEditingRecyclerAdapter;


public class TextEditorIcon {
    int imgResource;
    TextEditingRecyclerAdapter.TextEditorListener listener;

    public TextEditorIcon(TextEditingRecyclerAdapter.TextEditorListener textEditorListener, int i) {
        this.listener = textEditorListener;
        this.imgResource = i;
    }

    public TextEditorIcon() {
    }

    public TextEditingRecyclerAdapter.TextEditorListener getListener() {
        return this.listener;
    }

    public void setListener(TextEditingRecyclerAdapter.TextEditorListener textEditorListener) {
        this.listener = textEditorListener;
    }

    public int getImgResource() {
        return this.imgResource;
    }

    public void setImgResource(int i) {
        this.imgResource = i;
    }
}
