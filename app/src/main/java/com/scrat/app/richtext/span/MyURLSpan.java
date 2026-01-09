package com.scrat.app.richtext.span;

import android.os.Parcel;
import android.text.TextPaint;
import android.text.style.URLSpan;


public class MyURLSpan extends URLSpan {
    private int linkColor;
    private boolean linkUnderline;

    public MyURLSpan(String url, int linkColor, boolean linkUnderline) {
        super(url);
        this.linkColor = 0;
        this.linkUnderline = true;
        this.linkColor = linkColor;
        this.linkUnderline = linkUnderline;
    }

    public MyURLSpan(Parcel src) {
        super(src);
        this.linkColor = 0;
        this.linkUnderline = true;
        this.linkColor = src.readInt();
        this.linkUnderline = src.readInt() != 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeInt(this.linkColor);
        parcel.writeInt(this.linkUnderline ? 1 : 0);
    }

    @Override
    public void updateDrawState(TextPaint ds) {
        int i = this.linkColor;
        if (i == 0) {
            i = ds.linkColor;
        }
        ds.setColor(i);
        ds.setUnderlineText(this.linkUnderline);
    }
}
