package com.scrat.app.richtext.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;


public class BitmapUtil {
    public static boolean createImageThumbnail(String sourcePath, String targetPath) {
        Bitmap bitmap = createImageThumbnail(sourcePath);
        if (bitmap == null) {
            return false;
        }
        return saveImage(bitmap, targetPath);
    }

    public static Bitmap createImageThumbnail(String path) {
        return compressImage(800.0f, 0, true, false, path);
    }

    public static byte[] createImageThumbnailByte(String path) {
        Bitmap bmp = createImageThumbnail(path);
        if (bmp == null) {
            return null;
        }
        ByteArrayOutputStream stream = null;
        try {
            stream = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, stream);
            byte[] byteArray = stream.toByteArray();
            try {
                stream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return byteArray;
        } catch (Throwable th) {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
            }
            throw th;
        }
    }

    public static Bitmap compressImage(float size, int orientation, boolean scale, boolean isLow, String filePath) {
        float ratioY;
        float ratioY2;
        Bitmap bmp = null;
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            Bitmap bmp2 = BitmapFactory.decodeFile(filePath, options);
            int i = options.outHeight;
            float actualHeight = i;
            int i2 = options.outWidth;
            float actualWidth = i2;
            float destHeight = size;
            float destWidth = size;
            if (actualHeight > 0.0f && actualWidth > 0.0f) {
                if (size > 0.0f) {
                    if (scale) {
                        if (actualHeight > actualWidth) {
                            destWidth = (actualWidth * size) / actualHeight;
                            destHeight = size;
                        } else if (actualWidth > actualHeight) {
                            destHeight = (actualHeight * size) / actualWidth;
                            destWidth = size;
                        }
                    }
                    options.inSampleSize = calculateInSampleSize(i2, i, destWidth, destHeight);
                    options.inJustDecodeBounds = false;
                    options.inPurgeable = true;
                    options.inInputShareable = true;
                    options.inTempStorage = new byte[16384];
                    bmp = BitmapFactory.decodeFile(filePath, options);
                    if (bmp == null) {
                        if (bmp != null && !bmp.isRecycled()) {
                            bmp.recycle();
                            System.gc();
                        }
                        return null;
                    }
                    Bitmap scaledBitmap = Bitmap.createBitmap((int) destWidth, (int) destHeight, isLow ? Bitmap.Config.RGB_565 : Bitmap.Config.ARGB_8888);
                    int i3 = options.outWidth;
                    float ratioX = destWidth / i3;
                    int i4 = options.outHeight;
                    float ratioY3 = destHeight / i4;
                    float middleX = destWidth / 2.0f;
                    float middleY = destHeight / 2.0f;
                    if (scale) {
                        ratioY = ratioY3;
                        ratioY2 = middleY;
                    } else {
                        ratioX = ratioX > ratioY3 ? ratioX : ratioY3;
                        middleX = (i3 * ratioX) / 2.0f;
                        float middleY2 = (i4 * ratioX) / 2.0f;
                        ratioY = ratioX;
                        ratioY2 = middleY2;
                    }
                    Matrix scaleMatrix = new Matrix();
                    scaleMatrix.setScale(ratioX, ratioY, middleX, ratioY2);
                    ColorMatrix mSaturationMatrix = new ColorMatrix();
                    mSaturationMatrix.reset();
                    mSaturationMatrix.setSaturation(1.3f);
                    Paint paint = new Paint(2);
                    paint.setColorFilter(new ColorMatrixColorFilter(mSaturationMatrix));
                    Canvas canvas = new Canvas(scaledBitmap);
                    canvas.setMatrix(scaleMatrix);
                    float x = middleX - (bmp.getWidth() / 2.0f);
                    float y = ratioY2 - (bmp.getHeight() / 2.0f);
                    if (!scale) {
                        if (bmp.getWidth() > bmp.getHeight()) {
                            x -= (bmp.getWidth() - bmp.getHeight()) / 2.0f;
                        } else {
                            y -= (bmp.getHeight() - bmp.getWidth()) / 2.0f;
                        }
                    }
                    canvas.drawBitmap(bmp, x, y, paint);
                    Matrix matrix = new Matrix();
                    if (orientation == 90 || orientation == 180 || orientation == 270) {
                        matrix.postRotate(orientation);
                    }
                    Bitmap scaledBitmap2 = Bitmap.createBitmap(scaledBitmap, 0, 0, scaledBitmap.getWidth(), scaledBitmap.getHeight(), matrix, true);
                    if (!bmp.isRecycled()) {
                        bmp.recycle();
                        System.gc();
                    }
                    return scaledBitmap2;
                }
            }
            if (bmp2 == null || bmp2.isRecycled()) {
                return null;
            }
            bmp2.recycle();
            System.gc();
            return null;
        } catch (Throwable t) {
            try {
                t.printStackTrace();
                if (bmp == null || bmp.isRecycled()) {
                    return null;
                }
                bmp.recycle();
                System.gc();
                return null;
            } finally {
            }
        }
    }

    public static Bitmap zoomBitmap(Bitmap bitmap, int maxWidthOrHight) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        if (w > h) {
            int newHight = (maxWidthOrHight * h) / w;
            return zoomBitmap(bitmap, maxWidthOrHight, newHight);
        }
        int newHight2 = maxWidthOrHight * w;
        int newWidth = newHight2 / h;
        return zoomBitmap(bitmap, newWidth, maxWidthOrHight);
    }

    public static Bitmap zoomBitmapToFixWidth(Bitmap bitmap, int maxWidth) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int newHight = (maxWidth * h) / w;
        return zoomBitmap(bitmap, maxWidth, newHight);
    }

    public static Bitmap zoomBitmap(Bitmap bitmap, int width, int height) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        Matrix matrix = new Matrix();
        float scaleWidth = width / w;
        float scaleHeight = height / h;
        matrix.postScale(scaleWidth, scaleHeight);
        return Bitmap.createBitmap(bitmap, 0, 0, w, h, matrix, true);
    }

    private static int calculateInSampleSize(float outWidth, float outHeight, float reqWidth, float reqHeight) {
        if (reqHeight == 0.0f || reqWidth == 0.0f) {
            return 1;
        }
        int inSampleSize = 1;
        if (outHeight > reqHeight || outWidth > reqWidth) {
            int heightRatio = Math.round(outHeight / reqHeight);
            int widthRatio = Math.round(outWidth / reqWidth);
            inSampleSize = heightRatio < widthRatio ? heightRatio : widthRatio;
        }
        float totalPixels = outWidth * outHeight;
        float totalReqPixelsCap = reqWidth * reqHeight * 2.0f;
        while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
            inSampleSize++;
        }
        return inSampleSize;
    }

    private static boolean saveImage(Bitmap photo, String path) {
        BufferedOutputStream bos = null;
        try {
            try {
                bos = new BufferedOutputStream(new FileOutputStream(path, false));
                photo.compress(Bitmap.CompressFormat.JPEG, 100, bos);
                bos.flush();
                try {
                    bos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return true;
            } catch (Exception e2) {
                e2.printStackTrace();
                if (bos != null) {
                    try {
                        bos.close();
                    } catch (IOException e3) {
                        e3.printStackTrace();
                    }
                }
                return false;
            }
        } catch (Throwable th) {
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException e4) {
                    e4.printStackTrace();
                }
            }
            throw th;
        }
    }
}
