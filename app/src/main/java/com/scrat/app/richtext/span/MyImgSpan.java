package com.scrat.app.richtext.span;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.style.ImageSpan;


public class MyImgSpan extends ImageSpan {
    private Uri mUri;

    public MyImgSpan(Context context, Bitmap b, Uri uri) {
        super(context, b);
        this.mUri = uri;
    }

    @Override 
    public String getSource() {
        return this.mUri.toString();
    }
}
