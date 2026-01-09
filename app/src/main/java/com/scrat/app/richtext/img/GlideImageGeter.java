package com.scrat.app.richtext.img;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Html;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.gif.GifDrawable;

import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;

import java.util.HashSet;
import java.util.Iterator;


public class GlideImageGeter implements Html.ImageGetter {
    private final Context mContext;
    private final TextView mTextView;
    private HashSet<Target> targets = new HashSet<>();
    private HashSet<GifDrawable> gifDrawables = new HashSet<>();

    public void recycle() {
        this.targets.clear();
        Iterator<GifDrawable> it = this.gifDrawables.iterator();
        while (it.hasNext()) {
            GifDrawable gifDrawable = it.next();
            gifDrawable.setCallback(null);
            gifDrawable.recycle();
        }
        this.gifDrawables.clear();
    }

    public GlideImageGeter(Context context, TextView textView) {
        this.mContext = context;
        this.mTextView = textView;
    }
    @Override
    public Drawable getDrawable(String url) {
        if (url == null) {
            return null;
        }
        UrlDrawable urlDrawable = new UrlDrawable();

        if (isGif(url)) {
            
            Glide.with(mContext)
                    .asGif()
                    .load(url)
                    .into(new GifTarget(urlDrawable));
        } else {
            
            Glide.with(mContext)
                    .asBitmap()
                    .load(url)
                    .into(new BitmapTarget(urlDrawable));
        }

        return urlDrawable;
    }





















    private static boolean isGif(String path) {
        int index = path.lastIndexOf(46);
        return index > 0 && "gif".toUpperCase().equals(path.substring(index + 1).toUpperCase());
    }

    
    private class GifTarget extends SimpleTarget<GifDrawable> {
        private final UrlDrawable urlDrawable;





        private GifTarget(UrlDrawable urlDrawable) {
            this.urlDrawable = urlDrawable;
        }

        @Override
        public void onResourceReady(@NonNull GifDrawable resource, @Nullable Transition<? super GifDrawable> transition) {
                        GlideImageGeter glideImageGeter = GlideImageGeter.this;
            int w = glideImageGeter.getScreenSize(glideImageGeter.mContext).x;
            int hh = resource.getIntrinsicHeight();
            int ww = resource.getIntrinsicWidth();
            int high = ((w - 50) * hh) / ww;
            Rect rect = new Rect(20, 20, w - 30, high);
            resource.setBounds(rect);
            this.urlDrawable.setBounds(rect);
            this.urlDrawable.setDrawable(resource);
            GlideImageGeter.this.gifDrawables.add(resource);
            resource.setCallback(GlideImageGeter.this.mTextView);
            resource.start();
            resource.setLoopCount(-1);
            GlideImageGeter.this.mTextView.setText(GlideImageGeter.this.mTextView.getText());
            GlideImageGeter.this.mTextView.invalidate();
        }


















    }

    
    private class BitmapTarget extends SimpleTarget<Bitmap> {
        private final UrlDrawable urlDrawable;





        public BitmapTarget(UrlDrawable urlDrawable) {
            this.urlDrawable = urlDrawable;
        }





        @Override
        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
            Drawable drawable = new BitmapDrawable(GlideImageGeter.this.mContext.getResources(), resource);
            GlideImageGeter glideImageGeter = GlideImageGeter.this;
            int w = glideImageGeter.getScreenSize(glideImageGeter.mContext).x;
            int hh = drawable.getIntrinsicHeight();
            int ww = drawable.getIntrinsicWidth();
            int high = ((w - 40) * hh) / ww;
            Rect rect = new Rect(20, 20, w - 20, high);
            drawable.setBounds(rect);
            this.urlDrawable.setBounds(rect);
            this.urlDrawable.setDrawable(drawable);
            GlideImageGeter.this.mTextView.setText(GlideImageGeter.this.mTextView.getText());
            GlideImageGeter.this.mTextView.invalidate();
        }
    }

    
    public Point getScreenSize(Context context) {
        @SuppressLint("WrongConstant") WindowManager wm = (WindowManager) context.getSystemService("window");
        Point screenSize = new Point();
        wm.getDefaultDisplay().getSize(screenSize);
        return screenSize;
    }
}
