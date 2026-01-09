package com.scrat.app.richtext;


public class Part {
    private int end;
    private int start;

    public Part(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public int getStart() {
        return this.start;
    }

    public int getEnd() {
        return this.end;
    }

    public boolean isValid() {
        return this.start < this.end;
    }
}
