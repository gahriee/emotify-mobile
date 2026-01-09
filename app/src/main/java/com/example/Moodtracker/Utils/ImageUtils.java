package com.example.Moodtracker.Utils;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.widget.ImageView;
import com.squareup.picasso.Picasso;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;


public class ImageUtils {
    public static String encodeTobase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        if (bitmap != null) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
        }
        return Base64.encodeToString(byteArrayOutputStream.toByteArray(), 0);
    }

    public static Bitmap decodeBase64(String str) throws IllegalArgumentException {
        byte[] decode = Base64.decode(str, 0);
        return BitmapFactory.decodeByteArray(decode, 0, decode.length);
    }

    public static void loadBitmapByPicasso(Activity activity, Bitmap bitmap, ImageView imageView) {
        try {
            Uri fromFile = Uri.fromFile(File.createTempFile("temp_file_name", ".jpg", activity.getCacheDir()));
            OutputStream openOutputStream = activity.getContentResolver().openOutputStream(fromFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, openOutputStream);
            new BitmapFactory.Options().inSampleSize = 4;
            bitmap.recycle();
            openOutputStream.close();
            Picasso.get().load(fromFile).into(imageView);
        } catch (Exception e) {
            Log.e("LoadBitmapByPicasso", e.getMessage());
        }
    }

    public static void loadBitmapByPicasso(Activity activity, String str, ImageView imageView) {
        loadBitmapByPicasso(activity, decodeBase64(str), imageView);
    }

    public static Bitmap decreaseQuality(Bitmap bitmap, int i) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, i, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }
}
