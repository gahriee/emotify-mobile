package com.scrat.app.richtext.span;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Parcel;
import android.text.Layout;
import android.text.Spanned;
import android.text.style.BulletSpan;


public class MyBulletSpan extends BulletSpan {
    private static final int DEFAULT_COLOR = 0;
    private static final int DEFAULT_GAP_WIDTH = 2;
    private static final int DEFAULT_RADIUS = 3;
    private static Path bulletPath = null;
    private int bulletColor;
    private int bulletGapWidth;
    private int bulletRadius;

    public MyBulletSpan(int bulletColor, int bulletRadius, int bulletGapWidth) {
        this.bulletColor = 0;
        this.bulletRadius = 3;
        this.bulletGapWidth = 2;
        this.bulletColor = bulletColor != 0 ? bulletColor : 0;
        this.bulletRadius = bulletRadius != 0 ? bulletRadius : 3;
        this.bulletGapWidth = bulletGapWidth != 0 ? bulletGapWidth : 2;
    }

    public MyBulletSpan(Parcel src) {
        super(src);
        this.bulletColor = 0;
        this.bulletRadius = 3;
        this.bulletGapWidth = 2;
        this.bulletColor = src.readInt();
        this.bulletRadius = src.readInt();
        this.bulletGapWidth = src.readInt();
    }

    @Override 
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.bulletColor);
        dest.writeInt(this.bulletRadius);
        dest.writeInt(this.bulletGapWidth);
    }

    @Override 
    public int getLeadingMargin(boolean first) {
        return (this.bulletRadius * 2) + this.bulletGapWidth;
    }

    @Override 
    public void drawLeadingMargin(Canvas c, Paint p, int x, int dir, int top, int baseline, int bottom, CharSequence text, int start, int end, boolean first, Layout l) {
        if (((Spanned) text).getSpanStart(this) == start) {
            Paint.Style style = p.getStyle();
            int oldColor = p.getColor();
            p.setColor(this.bulletColor);
            p.setStyle(Paint.Style.FILL);
            if (c.isHardwareAccelerated()) {
                if (bulletPath == null) {
                    Path path = new Path();
                    bulletPath = path;
                    path.addCircle(0.0f, 0.0f, this.bulletRadius, Path.Direction.CW);
                }
                c.save();
                c.translate((this.bulletRadius * dir) + x, (top + bottom) / 2.0f);
                c.drawPath(bulletPath, p);
                c.restore();
            } else {
                

            }
            p.setColor(oldColor);
            p.setStyle(style);
        }
    }
}
