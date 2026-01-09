package com.example.Moodtracker.Emoji;

import com.vanniktech.emoji.EmojiManager;
import com.vanniktech.emoji.google.GoogleEmojiProvider;

import demo.ads.AdsApplication;


public class EmojiApplication extends AdsApplication {
    @Override
    public void onCreate() {
        super.onCreate();

        EmojiManager.install(new GoogleEmojiProvider());
    }
}
