package com.scrat.app.richtext.span;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Parcel;
import android.text.Layout;
import android.text.style.QuoteSpan;


public class MyQuoteSpan extends QuoteSpan {
    private static final int DEFAULT_COLOR = -16776961;
    private static final int DEFAULT_GAP_WIDTH = 2;
    private static final int DEFAULT_STRIPE_WIDTH = 2;
    private int quoteColor;
    private int quoteGapWidth;
    private int quoteStripeWidth;

    public MyQuoteSpan(int quoteColor, int quoteStripeWidth, int quoteGapWidth) {
        this.quoteColor = quoteColor != 0 ? quoteColor : DEFAULT_COLOR;
        this.quoteStripeWidth = quoteStripeWidth != 0 ? quoteStripeWidth : 2;
        this.quoteGapWidth = quoteGapWidth != 0 ? quoteGapWidth : 2;
    }

    public MyQuoteSpan(Parcel src) {
        super(src);
        this.quoteColor = src.readInt();
        this.quoteStripeWidth = src.readInt();
        this.quoteGapWidth = src.readInt();
    }

    @Override 
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.quoteColor);
        dest.writeInt(this.quoteStripeWidth);
        dest.writeInt(this.quoteGapWidth);
    }

    @Override 
    public int getLeadingMargin(boolean first) {
        return this.quoteStripeWidth + this.quoteGapWidth;
    }

    @Override 
    public void drawLeadingMargin(Canvas c, Paint p, int x, int dir, int top, int baseline, int bottom, CharSequence text, int start, int end, boolean first, Layout layout) {
        Paint.Style style = p.getStyle();
        int color = p.getColor();
        p.setStyle(Paint.Style.FILL);
        p.setColor(this.quoteColor);
        c.drawRect(x, top, (this.quoteGapWidth * dir) + x, bottom, p);
        p.setStyle(style);
        p.setColor(color);
    }
}
