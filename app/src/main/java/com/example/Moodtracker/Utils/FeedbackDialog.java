package com.example.Moodtracker.Utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import com.example.Moodtracker.R;


public class FeedbackDialog extends Dialog {
    Context context;

    public FeedbackDialog(Context context) {
        super(context);
        this.context = context;
    }

    @Override 
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.feedback_dialog_layout);
        final RatingBar ratingBar = (RatingBar) findViewById(R.id.ratingPB);
        final Button button = (Button) findViewById(R.id.submitBtn);
        final ImageView imageView = (ImageView) findViewById(R.id.ratingImg);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -2);
        ratingBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() { 
            @Override 
            public final void onRatingChanged(RatingBar ratingBar2, float f, boolean z) {
                FeedbackDialog.oncreats(button, imageView, ratingBar2, f, z);
            }
        });
        button.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                FeedbackDialog.this.ratingBar(ratingBar, view);
            }
        });
    }

    public static void oncreats(Button button, ImageView imageView, RatingBar ratingBar, float f, boolean z) {
        button.setEnabled(f > 0.0f);
        int i = (int) f;
        if (i == 2) {
            imageView.setBackgroundResource(R.drawable.r2);
        } else if (i == 3) {
            imageView.setBackgroundResource(R.drawable.r3);
        } else if (i == 4) {
            imageView.setBackgroundResource(R.drawable.r4);
        } else if (i == 5) {
            imageView.setBackgroundResource(R.drawable.r5);
        } else {
            imageView.setBackgroundResource(R.drawable.r1);
        }
        if (f > 3.0f) {
            button.setText(R.string.rate_us);
        } else {
            button.setText(R.string.feedback);
        }
    }

    public void ratingBar(RatingBar ratingBar, View view) {

        dismiss();





    }


}
