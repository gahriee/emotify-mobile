package com.example.Moodtracker.Activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.Moodtracker.R;
import com.example.Moodtracker.Themes.AppTheme;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityUserInformationBinding;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

import demo.ads.GoogleAds;


public class UserInformationActivity extends AppCompatActivity {
    ActivityUserInformationBinding binding;
    String currentPhotoPath;
    String password;
    Snackbar snackbar;
    String userName;
    boolean imgSelected = false;
    private boolean showDialog = true;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityUserInformationBinding inflate = ActivityUserInformationBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());

        Utils.makeTransparentStatusBar(this);
        setUpTheme(new ThemesHandler().getAppTheme(this));
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        // Update toolbar title
        TextView titleToolbar = findViewById(R.id.titleToolbar);
        if (titleToolbar != null) {
            titleToolbar.setText(R.string.profile);
        }
        
        this.binding.parentLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                UserInformationActivity.this.snackbaron(view);
            }
        });
        this.binding.userNameInp.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                UserInformationActivity.this.isShownon(view);
            }
        });
        String[] userNameAndPasswordInformation = AppInformationUtils.getUserNameAndPasswordInformation(this);
        String str = userNameAndPasswordInformation[0];
        this.userName = str;
        this.password = userNameAndPasswordInformation[1];
        if (!str.equals("")) {
            this.binding.userNameInp.setText(this.userName);
        }
        this.binding.cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                UserInformationActivity.this.onBackPressed(view);
            }
        });
        Bitmap userPicInformation = AppInformationUtils.getUserPicInformation(this);
        if (userPicInformation != null) {
            this.binding.profilePic.setImageBitmap(userPicInformation);
        }
        this.binding.userNameInp.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                if (UserInformationActivity.this.binding.userNameInp.getText().toString().equals(UserInformationActivity.this.userName)) {
                    UserInformationActivity.this.binding.cancelBtn.setVisibility(View.VISIBLE);
                    UserInformationActivity.this.binding.saveBtn.setVisibility(View.GONE);
                } else {
                    UserInformationActivity.this.binding.cancelBtn.setVisibility(View.GONE);
                    UserInformationActivity.this.binding.saveBtn.setVisibility(View.VISIBLE);
                }
            }
        });
        this.binding.editPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                UserInformationActivity.this.onback(view);
            }
        });
        this.binding.saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                UserInformationActivity.this.viewoj(view);
            }
        });
    }

    public void snackbaron(View view) {
        Snackbar snackbar = this.snackbar;
        if (snackbar == null || !snackbar.isShown()) {
            return;
        }
        this.snackbar.dismiss();
    }

    public void isShownon(View view) {
        Snackbar snackbar = this.snackbar;
        if (snackbar == null || !snackbar.isShown()) {
            return;
        }
        this.snackbar.dismiss();
    }

    public void onBackPressed(View view) {
        onBackPressed();
    }

    public void onback(View view) {
        Utils.hideSoftKeyboard(this);
        this.snackbar = Snackbar.make(this.binding.parentLayout, "", -2);
        View inflate = getLayoutInflater().inflate(R.layout.custom_snackbar_layout, (ViewGroup) null);
        this.snackbar.getView().setBackgroundColor(0);
        @SuppressLint("RestrictedApi") Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) this.snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 0);
        inflate.findViewById(R.id.addPhotoBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                UserInformationActivity.this.userforms(view2);
            }
        });
        inflate.findViewById(R.id.openCameraBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                UserInformationActivity.this.viewon(view2);
            }
        });
        inflate.findViewById(R.id.closeMenuImg).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                UserInformationActivity.this.snackbarof(view2);
            }
        });
        snackbarLayout.addView(inflate, 0);
        this.snackbar.setAnimationMode(BaseTransientBottomBar.ANIMATION_MODE_SLIDE);
        this.snackbar.show();
    }

    public void userforms(View view) {
        this.snackbar.dismiss();
        startActivityForResult(new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI), 200);
    }

    public void viewon(View view) {
        this.snackbar.dismiss();
        askCameraPermission();
    }

    public void snackbarof(View view) {
        this.snackbar.dismiss();
    }

    public void viewoj(View view) {
        Utils.hideSoftKeyboard(this);
        Snackbar snackbar = this.snackbar;
        if (snackbar != null && snackbar.isShown()) {
            this.snackbar.dismiss();
        }
        if (this.imgSelected) {
            AppInformationUtils.setUserPicInformation(this, this.binding.profilePic);
        }
        if (this.binding.userNameInp.getText().toString().isEmpty()) {
            AppInformationUtils.setUserInformation(this, getResources().getString(R.string.hi), AppInformationUtils.getPasswordInformation(this), AppInformationUtils.getAnswerInformation(this)[1], AppInformationUtils.getAnswerInformation(this)[0]);
        } else {
            AppInformationUtils.setUserInformation(this, this.binding.userNameInp.getText().toString(), AppInformationUtils.getPasswordInformation(this), AppInformationUtils.getAnswerInformation(this)[1], AppInformationUtils.getAnswerInformation(this)[0]);
        }
        Toast.makeText(this, getResources().getString(R.string.information_saved), Toast.LENGTH_SHORT).show();
        onBackPressed();
    }

    private void setUpTheme(AppTheme appTheme) {
        try {
            this.binding.parentLayout.setBackground(getResources().getDrawable(appTheme.getBgImg()));
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
        }
        if (appTheme.isDark()) {
            this.binding.profileHeadingTv.setTextColor(getResources().getColor(R.color.white));
        }
    }

    private void askCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, "android.permission.CAMERA") != 0) {
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.CAMERA"}, 101);
        } else {
            openCamera();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        this.showDialog = true;
    }

    private void openCamera() {
        startActivityForResult(new Intent("android.media.action.IMAGE_CAPTURE"), 102);
    }

    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 101 && iArr.length > 0 && iArr[0] == 0) {
            openCamera();
        }
    }

    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        this.showDialog = false;
        if (i == 102 && i2 == -1) {
            this.binding.profilePic.setImageBitmap((Bitmap) intent.getExtras().get("data"));
            this.binding.saveBtn.setVisibility(View.VISIBLE);
            this.binding.cancelBtn.setVisibility(View.GONE);
            this.imgSelected = true;
        }
        if (i == 200 && i2 == -1) {
            Uri data = intent.getData();
            this.currentPhotoPath = data.toString();
            this.binding.profilePic.setVisibility(View.VISIBLE);
            this.binding.profilePic.setImageURI(data);
            this.binding.cancelBtn.setVisibility(View.GONE);
            this.binding.saveBtn.setVisibility(View.VISIBLE);
            this.imgSelected = true;
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {

        Snackbar snackbar = this.snackbar;
        if (snackbar != null && snackbar.isShown()) {
            this.snackbar.dismiss();
        } else {
            setResult(-1, new Intent());
            finish();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (AppInformationUtils.getPasswordEnabled(this) && this.showDialog && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            new LockDialogUtil(this).showDialog();
        }
    }
}