package com.example.Moodtracker.DatabaseClasses.Entities;


public class OtherViews {
    String imgCode;
    String imgDescription;
    String noteId;
    String recordingDescription;
    String recordingName;
    String recordingPath;
    int viewId;
    int viewResourceId;

    public int getViewId() {
        return this.viewId;
    }

    public void setViewId(int i) {
        this.viewId = i;
    }

    public int getViewResourceId() {
        return this.viewResourceId;
    }

    public void setViewResourceId(int i) {
        this.viewResourceId = i;
    }

    public String getNoteId() {
        return this.noteId;
    }

    public void setNoteId(String str) {
        this.noteId = str;
    }

    public String getImgCode() {
        return this.imgCode;
    }

    public void setImgCode(String str) {
        this.imgCode = str;
    }

    public String getRecordingName() {
        return this.recordingName;
    }

    public void setRecordingName(String str) {
        this.recordingName = str;
    }

    public String getRecordingPath() {
        return this.recordingPath;
    }

    public void setRecordingPath(String str) {
        this.recordingPath = str;
    }

    public String getImgDescription() {
        return this.imgDescription;
    }

    public void setImgDescription(String str) {
        this.imgDescription = str;
    }

    public String getRecordingDescription() {
        return this.recordingDescription;
    }

    public void setRecordingDescription(String str) {
        this.recordingDescription = str;
    }
}
