package com.example.Moodtracker.Activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.Moodtracker.R;

import demo.ads.GoogleAds;


public class SeconMain extends AppCompatActivity {
    ImageView linprivacy;
    ImageView linrate;
    ImageView linshare;
    String[] permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
            new String[]{
                    "android.permission.READ_MEDIA_VIDEO",
                    "android.permission.READ_MEDIA_AUDIO",
                    "android.permission.RECORD_AUDIO",
                    "android.permission.CAMERA",
                    "android.permission.READ_MEDIA_IMAGES"}
            : new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"};


    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_secon_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        GoogleAds.getInstance().admobBanner(this, findViewById(R.id.nativeLay));


        String str = "https://play.google.com/store/apps/details?id=" + getPackageName();


        ImageView linearLayout2 = (ImageView) findViewById(R.id.linrate);
        this.linrate = linearLayout2;
        linearLayout2.setOnClickListener(new View.OnClickListener() {

            public void onClick(View view) {
                try {
                    SeconMain startActivity = SeconMain.this;
                    startActivity.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=" + SeconMain.this.getPackageName())));
                } catch (ActivityNotFoundException unused) {
                    SeconMain startActivity2 = SeconMain.this;
                    startActivity2.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://play.google.com/store/apps/details?id=" + SeconMain.this.getPackageName())));
                }
            }
        });
        ImageView linearLayout3 = (ImageView) findViewById(R.id.linshare);
        this.linshare = linearLayout3;
        linearLayout3.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Intent intent = new Intent("android.intent.action.SEND");
                intent.setType("text/plain");
                intent.putExtra("android.intent.extra.TEXT", "Blood Pressure App-BP Monitor\n-check your blood pressure and health\n" + str);
                SeconMain.this.startActivityForResult(Intent.createChooser(intent, "Share via"), 9);
            }
        });
        ImageView linearLayout4 = (ImageView) findViewById(R.id.linprivacy);
        this.linprivacy = linearLayout4;
        linearLayout4.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                SeconMain.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(SeconMain.this.getString(R.string.privacy_policy))));

            }
        });
        findViewById(R.id.start).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                        ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.READ_MEDIA_VIDEO") == 0 &&
                                ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.READ_MEDIA_AUDIO") == 0 &&
                                ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.RECORD_AUDIO") == 0 &&
                                ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.CAMERA") == 0 &&
                                ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.READ_MEDIA_IMAGES") == 0

                        : ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.WRITE_EXTERNAL_STORAGE") == 0 &&
                        ActivityCompat.checkSelfPermission(SeconMain.this, "android.permission.READ_EXTERNAL_STORAGE") == 0) {
                    SeconMain.this.startActivity(new Intent(SeconMain.this, EntryActivity.class));


                } else {
                    ActivityCompat.requestPermissions(SeconMain.this, permission, 1101);
                }


            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, ExitScreen.class));
    }


    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1101) {

            SeconMain.this.startActivity(new Intent(SeconMain.this, EntryActivity.class));

        }

    }

}
