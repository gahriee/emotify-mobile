package com.example.Moodtracker.DatabaseClasses.Entities;


public class Favourites {


    int id;
    String notesId;

    public Favourites() {
    }

    public int getId() {
        return this.id;
    }

    public void setId(int i) {
        this.id = i;
    }

    public String getNotesId() {
        return this.notesId;
    }

    public void setNotesId(String str) {
        this.notesId = str;
    }
}
