package com.example.Moodtracker.AudioRecorder;

import android.os.Handler;
import android.os.Looper;


public class RecorderTimer {
    OnTimeTickListener listener;
    private Runnable runnable;
    private Handler handler = new Handler(Looper.getMainLooper());
    private long duration = 0;
    private long delay = 100;

    
    public interface OnTimeTickListener {
        void onTimerTick(String str);
    }

    static long access$014(RecorderTimer recorderTimer, long j) {
        long j2 = recorderTimer.duration + j;
        recorderTimer.duration = j2;
        return j2;
    }

    public RecorderTimer(final OnTimeTickListener onTimeTickListener) {
        this.listener = onTimeTickListener;
        this.runnable = new Runnable() {
            @Override
            public void run() {
                RecorderTimer recorderTimer = RecorderTimer.this;
                RecorderTimer.access$014(recorderTimer, recorderTimer.delay);
                RecorderTimer.this.handler.postDelayed(RecorderTimer.this.runnable, RecorderTimer.this.delay);
                onTimeTickListener.onTimerTick(RecorderTimer.this.format());
            }
        };
    }

    public String format() {
        long j = this.duration;
        long j2 = j % 1000;
        long j3 = (j / 1000) % 60;
        long j4 = (j / 60000) % 60;
        long j5 = j / 3600000;
        Object[] objArr = new Object[3];
        Long valueOf = Long.valueOf(j4);
        if (j5 > 0) {
            objArr[0] = valueOf;
            objArr[1] = Long.valueOf(j3);
            objArr[2] = Long.valueOf(j2 / 10);
            return String.format("%02d:%02d:%02d.%02d", objArr);
        }
        objArr[0] = valueOf;
        objArr[1] = Long.valueOf(j3);
        objArr[2] = Long.valueOf(j2 / 10);
        return String.format("%02d:%02d.%02d", objArr);
    }

    public void start() {
        this.handler.postDelayed(this.runnable, this.delay);
    }

    public void stop() {
        this.handler.removeCallbacks(this.runnable);
        this.duration = 0L;
    }

    public void pause() {
        this.handler.removeCallbacks(this.runnable);
    }
}
