package com.example.Moodtracker.Utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import androidx.core.view.ViewCompat;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.haibin.calendarview.Calendar;
import com.haibin.calendarview.MonthView;


public class CustomMonthView extends MonthView {
    private final Context context;
    private final int cornerRadius;
    private final int margin;
    private final float strokeWidth;
    private final AppTheme theme;
    private final int themeColor;

    public CustomMonthView(Context context) {
        super(context);
        this.margin = 10;
        this.cornerRadius = 10;
        this.strokeWidth = 5.0f;
        this.context = context;
        AppTheme appTheme = new ThemesHandler().getAppTheme((Activity) context);
        this.theme = appTheme;
        this.themeColor = context.getResources().getColor(appTheme.getThemeColor());
    }

    @Override 
    protected boolean onDrawSelected(Canvas canvas, Calendar calendar, int i, int i2, boolean z) {
        Paint paint = new Paint();
        paint.setColor(this.themeColor);
        paint.setStrokeWidth(5.0f);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(i + 10, i2 + 10, (this.mItemWidth + i) - 10, (this.mItemHeight + i2) - 10, 10.0f, 10.0f, paint);
        return true;
    }

    @Override 
    protected void onDrawScheme(Canvas canvas, Calendar calendar, int i, int i2) {
        Paint paint = new Paint();
        paint.setColor(this.themeColor);
        paint.setStrokeWidth(5.0f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);
        canvas.drawRoundRect(i + 10, i2 + 10, (this.mItemWidth + i) - 10, (this.mItemHeight + i2) - 10, 10.0f, 10.0f, paint);
    }

    @Override 
    protected void onDrawText(Canvas canvas, Calendar calendar, int i, int i2, boolean z, boolean z2) {
        Paint paint = new Paint();
        paint.setColor(this.context.getResources().getColor(R.color.half_transparent_color));
        paint.setStrokeWidth(5.0f);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(i + 10, i2 + 10, (this.mItemWidth + i) - 10, (this.mItemHeight + i2) - 10, 10.0f, 10.0f, paint);
        Paint paint2 = new Paint();
        if (this.theme.isDark()) {
            paint2.setColor(-1);
        } else {
            paint2.setColor(ViewCompat.MEASURED_STATE_MASK);
        }
        paint2.setStyle(Paint.Style.FILL);
        paint2.setAntiAlias(true);
        float f2 = this.mTextBaseLine + i2;
        int i3 = (this.mItemWidth / 2) + i;
        paint2.setTextSize(25.0f);
        canvas.drawText(String.valueOf(calendar.getDay()), i3 - (paint2.measureText(String.valueOf(calendar.getDay())) / 2.0f), f2 - 10.0f, paint2);
    }
}
