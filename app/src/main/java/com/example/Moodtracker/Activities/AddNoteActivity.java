package com.example.Moodtracker.Activities;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Html;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Moodtracker.Adapters.MoodAdapter;
import com.example.Moodtracker.Adapters.TextEditingRecyclerAdapter;
import com.example.Moodtracker.Adapters.EmotionAdapter;

import com.example.Moodtracker.AudioRecorder.RecorderTimer;
import com.example.Moodtracker.AudioRecorder.WaveformView;
import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.Entities.OtherViews;
import com.example.Moodtracker.Models.TextEditorIcon;
import com.example.Moodtracker.Themes.ThemesHandler;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.Constants;
import com.example.Moodtracker.Utils.ImageUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityAddNoteBinding;

import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.scrat.app.richtext.RichEditText;
import com.skydoves.balloon.ArrowOrientation;
import com.skydoves.balloon.ArrowPositionRules;
import com.skydoves.balloon.Balloon;
import com.skydoves.balloon.BalloonAnimation;
import com.skydoves.balloon.BalloonSizeSpec;
import com.squareup.picasso.Picasso;
import com.vanniktech.emoji.EmojiPopup;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent;
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener;

import demo.ads.GoogleAds;

import com.example.Moodtracker.Models.Emotion;
import com.example.Moodtracker.Utils.EmotionService;
import com.example.Moodtracker.Adapters.EmojiGridAdapter;


public class AddNoteActivity extends AppCompatActivity implements RecorderTimer.OnTimeTickListener {

    Dialog audioPlayingDialog;
    ActivityAddNoteBinding binding;
    private ImageButton btnDelete;
    private ImageButton btnDone;
    private ImageView btnRecord;
    String currentDate;


    DbHandler db;
    Dialog dialog;
    ArrayList<String> imgIdList;
    MediaPlayer mediaPlayer;
    String noteId;
    RichEditText operationsEditText;
    EmojiPopup popupTitle;
    private MediaRecorder recorder;
    private RecorderTimer recorderTimer;
    DatePickerDialog.OnDateSetListener setListener;
    Snackbar snackbar;
    private TextView startRecordingTV;
    Snackbar textEditingSnackbar;
    private int themeColor;
    private TextView tvTimer;
    private WaveformView waveformView;
    private int moodImgResource = R.drawable.m_exiting;
    Notes notes = new Notes();
    OtherViews otherViews = new OtherViews();
    List<OtherViews> otherViewsList = new ArrayList();
    List<String> otherViewsIdList = new ArrayList();
    boolean isRecording = false;
    private final String[] permissions = {"android.permission.RECORD_AUDIO"};
    private boolean permissionsGranted = false;
    private String dirPath = "";
    private String filename = "";
    private boolean isPaused = false;
    private boolean showDialog = true;
    private final List<Bitmap> bitmapList = new ArrayList();

    // New fields for emotions
    private EmotionService emotionService;
    private List<Emotion> emotions = new ArrayList<>();
    private Emotion selectedEmotion;
    private String selectedEmotionIcon = "😃"; // Default emoji

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityAddNoteBinding inflate = ActivityAddNoteBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());

        // Initialize emotion service
        try {
            emotionService = new EmotionService(this);
        } catch (Exception e) {
            Log.e("AddNoteActivity", "Failed to initialize EmotionService: " + e.getMessage());
            e.printStackTrace();
            // Continue without EmotionService - we'll fall back to static moods
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setFocusListener(this.binding.titleInp);
        setFocusListener(this.binding.descInp);
        Utils.makeTransparentStatusBar(this);


        this.themeColor = new ThemesHandler().getAppTheme(this).getThemeColor();
        this.db = new DbHandler(this);
        this.dialog = new Dialog(this);
        this.noteId = getIntent().getStringExtra("notesId");
        this.imgIdList = getIntent().getStringArrayListExtra("imgIdList");
        this.setListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public final void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
                AddNoteActivity.this.datePicker(datePicker, i, i2, i3);
            }
        };
        ActivityAddNoteBinding activityAddNoteBinding = this.binding;
        this.operationsEditText = activityAddNoteBinding.titleInp;

        this.popupTitle = EmojiPopup.Builder.fromRootView(activityAddNoteBinding.parentLayout).build(this.operationsEditText);
        this.binding.moodIV.setDrawingCacheEnabled(true);
        if (this.noteId != null) {
            initViewsWithPreviouseData();
        } else {
            setUpNewNoteData();
        }
        this.binding.cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.ok(view);
            }
        });
        this.binding.deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.onBackPressed(view);
            }
        });
        this.binding.saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.viewof(view);
            }
        });
        this.binding.dateLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.viewapp(view);
            }
        });
        this.binding.attachPhotoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.hideSoftKeyboard(view);
            }
        });
        this.binding.addEmojiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.attachmentOptionsdf(view);
            }
        });
        KeyboardVisibilityEvent.setEventListener(this, new KeyboardVisibilityEventListener() {
            @Override
            public void onVisibilityChanged(boolean z) {
                if (z) {
                    return;
                }
                AddNoteActivity.this.binding.attachmentOptions.setVisibility(View.VISIBLE);
            }
        });
        this.binding.recordVoiceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.parentLayout(view);
            }
        });
        this.binding.editTextFontBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.handleAudioFilevi(view);
            }
        });
        this.binding.moodIV.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.emojiarrvv(view);
            }
        });
        disableKeyboard();
    }

    public void datePicker(DatePicker datePicker, int i, int i2, int i3) {
        this.binding.date.setText(i3 + "/" + (i2 + 1) + "/" + i);
    }

    public void ok(View view) {
        onBackPressed();
    }

    public void onBackPressed(View view) {

        onBackPressed();
    }

    public void viewof(View view) {
        this.binding.saveBtn.setEnabled(false);
        Utils.hideSoftKeyboard(this);
        setPlaneTheme();
        saveNotes();
    }

    public void viewapp(View view) {
        String[] split = this.binding.date.getText().toString().split("/");
        String trim = split[0].trim();
        String trim2 = split[1].trim();


        DatePickerDialog datePickerDialog = new DatePickerDialog(this, R.style.Base_Theme_AppCompat_Dialog_MinWidth, this.setListener, Integer.parseInt(split[2].trim()), Integer.parseInt(trim2) - 1, Integer.parseInt(trim));
        datePickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        datePickerDialog.show();
    }

    public void hideSoftKeyboard(View view) {
        Utils.hideSoftKeyboard(this);
        this.snackbar = Snackbar.make(this.binding.parentLayout, "", -2);
        View inflate = getLayoutInflater().inflate(R.layout.custom_snackbar_layout, (ViewGroup) null);
        this.snackbar.getView().setBackgroundColor(0);
        @SuppressLint("RestrictedApi") Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) this.snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 0);
        inflate.findViewById(R.id.closeMenuImg).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                AddNoteActivity.this.snackbar(view2);
            }
        });
        LinearLayout linearLayout = (LinearLayout) inflate.findViewById(R.id.addPhotoBtn);
        LinearLayout linearLayout2 = (LinearLayout) inflate.findViewById(R.id.openCameraBtn);
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                AddNoteActivity.this.snackbar.dismiss();
                try {
                    AddNoteActivity.this.startActivityForResult(new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI), 200);
                } catch (Exception e) {
                    AddNoteActivity addNoteActivity = AddNoteActivity.this;
                    Toast.makeText(addNoteActivity, addNoteActivity.getResources().getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                }
            }
        });
        linearLayout2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                AddNoteActivity.this.snackbar.dismiss();
                AddNoteActivity.this.askCameraPermission();
            }
        });
        Utils.setTint((ImageView) linearLayout.getChildAt(0), this.themeColor, this);
        Utils.setTint((ImageView) linearLayout2.getChildAt(0), this.themeColor, this);
        snackbarLayout.addView(inflate, 0);
        this.snackbar.setAnimationMode(BaseTransientBottomBar.ANIMATION_MODE_SLIDE);
        this.snackbar.show();
    }

    public void snackbar(View view) {
        this.snackbar.dismiss();
    }

    public void attachmentOptionsdf(View view) {
        this.popupTitle.toggle();
        this.binding.attachmentOptions.setVisibility(View.GONE);
    }

    public void parentLayout(View view) {
        Utils.hideSoftKeyboard(this);
        this.snackbar = Snackbar.make(this.binding.parentLayout, "", -2);
        View inflate = getLayoutInflater().inflate(R.layout.audio_options_snackbar_layout, (ViewGroup) null);
        LinearLayout linearLayout = (LinearLayout) inflate.findViewById(R.id.recordAudioLayout);
        LinearLayout linearLayout2 = (LinearLayout) inflate.findViewById(R.id.storageAudioLayout);
        Utils.setTint((ImageView) linearLayout.getChildAt(0), this.themeColor, this);
        Utils.setTint((ImageView) linearLayout2.getChildAt(0), this.themeColor, this);
        ((ImageView) inflate.findViewById(R.id.closeMenuImg)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                AddNoteActivity.this.snackbardi(view2);
            }
        });
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                AddNoteActivity.this.snackbarview(view2);
            }
        });
        linearLayout2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                AddNoteActivity.this.handleAudioFileview(view2);
            }
        });
        handleSnackbars(this.snackbar, inflate);
    }

    public void snackbardi(View view) {
        this.snackbar.dismiss();
    }

    public void snackbarview(View view) {
        this.snackbar.dismiss();
        handleAudioRecording();
    }

    public void handleAudioFileview(View view) {
        this.snackbar.dismiss();
        handleAudioFile();
    }

    public void handleAudioFilevi(View view) {
        Utils.hideSoftKeyboard(this);
        this.textEditingSnackbar = Snackbar.make(this.binding.parentLayout, "", -2);
        View inflate = getLayoutInflater().inflate(R.layout.text_editing_snackbar_layout, (ViewGroup) null);
        handleSnackbars(this.textEditingSnackbar, inflate);
        handleSnackbarButtons(inflate);
    }

    public void emojiarrvv(View view) {
        emojiarr();
    }

    private void handleAudioFile() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("audio/*");
        startActivityForResult(intent, 99);
    }

    private void setFocusListener(final RichEditText richEditText) {
        richEditText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean z) {
                AddNoteActivity.this.richEditTextrich(richEditText, view, z);
            }
        });
    }

    public void richEditTextrich(RichEditText richEditText, View view, boolean z) {
        if (z) {
            this.operationsEditText = richEditText;
            this.binding.attachmentOptions.setVisibility(android.view.View.VISIBLE);
            this.popupTitle.dismiss();

            this.popupTitle = EmojiPopup.Builder.fromRootView(this.binding.parentLayout).build(this.operationsEditText);
        }
    }

    void handleSnackbarButtons(View view) {
        RecyclerView recyclerView = (RecyclerView) view.findViewById(R.id.textEditingRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, androidx.recyclerview.widget.RecyclerView.HORIZONTAL, false));
        ArrayList arrayList = new ArrayList();
        arrayList.add(new TextEditorIcon(new TextEditingRecyclerAdapter.TextEditorListener() {
            @Override
            public final void onTextEditorIconClicked() {
                RichEditText richEditText = AddNoteActivity.this.operationsEditText;
                richEditText.bold(true ^ richEditText.contains(1));
            }
        }, R.drawable.ic_bold));
        arrayList.add(new TextEditorIcon(new TextEditingRecyclerAdapter.TextEditorListener() {
            @Override
            public final void onTextEditorIconClicked() {


            }
        }, R.drawable.ic_italic));
        arrayList.add(new TextEditorIcon(new TextEditingRecyclerAdapter.TextEditorListener() {
            @Override
            public void onTextEditorIconClicked() {


            }
        }, R.drawable.ic_underline));
        arrayList.add(new TextEditorIcon(new TextEditingRecyclerAdapter.TextEditorListener() {
            @Override
            public void onTextEditorIconClicked() {
                AddNoteActivity.this.operationsEditText.undo();
            }
        }, R.drawable.ic_undo));
        arrayList.add(new TextEditorIcon(new TextEditingRecyclerAdapter.TextEditorListener() {
            @Override
            public void onTextEditorIconClicked() {
                AddNoteActivity.this.operationsEditText.redo();
            }
        }, R.drawable.ic_redo));
        arrayList.add(new TextEditorIcon(new TextEditingRecyclerAdapter.TextEditorListener() {
            @Override
            public final void onTextEditorIconClicked() {


            }
        }, R.drawable.ic_strikethrough));
        recyclerView.setAdapter(new TextEditingRecyclerAdapter(arrayList));
    }

    private void disableKeyboard() {
        this.binding.attachmentOptions.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.addnoteof(view);
            }
        });
        this.binding.toolbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.hideSoftKeyboardadd(view);
            }
        });
        this.binding.parentLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.hideSoftKeyboardnotes(view);
            }
        });
    }

    public void addnoteof(View view) {
        Utils.hideSoftKeyboard(this);
    }

    public void hideSoftKeyboardadd(View view) {
        Utils.hideSoftKeyboard(this);
    }

    public void hideSoftKeyboardnotes(View view) {
        Utils.hideSoftKeyboard(this);
    }

    private void handleSnackbars(final Snackbar snackbar, View view) {
        snackbar.getView().setBackgroundColor(0);
        @SuppressLint("RestrictedApi") Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 0);
        snackbarLayout.addView(view, 0);
        snackbar.setAnimationMode(BaseTransientBottomBar.ANIMATION_MODE_SLIDE);
        ImageView imageView = (ImageView) view.findViewById(R.id.closeEditingImg);
        if (imageView != null) {
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view2) {
                    snackbar.dismiss();
                }
            });
            Utils.setTint(imageView, this.themeColor, this);
        }
        ImageView imageView2 = (ImageView) view.findViewById(R.id.doneEditingImg);
        if (imageView2 != null) {
            imageView2.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view2) {
                    snackbar.dismiss();
                }
            });
            Utils.setTint(imageView2, this.themeColor, this);
        }
        ((TextView) view.findViewById(R.id.headingTv)).setTextColor(getResources().getColor(this.themeColor));
        snackbar.show();
    }

    private void pauseRecorder() {
        if (Build.VERSION.SDK_INT >= 24) {
            this.recorder.pause();
            this.isPaused = true;
            this.btnRecord.setImageResource(R.drawable.ic_record);
            this.recorderTimer.pause();
        }
    }

    private void resumeRecorder() {
        if (Build.VERSION.SDK_INT >= 24) {
            this.recorder.resume();
            this.isPaused = false;
            this.btnRecord.setImageResource(R.drawable.ic_pause);
            this.recorderTimer.start();
        }
    }

    private void stopRecorder() {
        this.recorderTimer.stop();
        try {
            this.recorder.stop();
            this.recorder.release();
        } catch (Exception e) {
        }
        this.isPaused = false;
        this.isRecording = false;
        this.btnDone.setVisibility(View.GONE);
        this.btnDelete.setClickable(false);
        this.btnDelete.setImageResource(R.drawable.ic_delete_disabled);
        this.btnRecord.setImageResource(R.drawable.ic_record);
        this.tvTimer.setText("00:00:00");
        this.waveformView.clear();
    }

    private void startRecording() {
        if (!this.permissionsGranted) {
            ActivityCompat.requestPermissions(this, this.permissions, 200);
            return;
        }
        this.recorder = new MediaRecorder();
        this.dirPath = getExternalCacheDir().getAbsolutePath() + "/";
        String format = new SimpleDateFormat("yyyy.MM.DD_hh_mm.ss", Locale.ENGLISH).format(new Date());
        this.filename = ".audio_record_" + format;
        this.recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        this.recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        this.recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        MediaRecorder mediaRecorder = this.recorder;
        mediaRecorder.setOutputFile(this.dirPath + this.filename + ".mp3");
        try {
            if (!this.isRecording) {
                this.recorder.prepare();
                this.recorder.start();
            }
        } catch (IOException | IllegalStateException e) {
            e.printStackTrace();
        }
        this.btnRecord.setImageResource(R.drawable.ic_pause);
        this.isRecording = true;
        this.isPaused = false;
        this.recorderTimer.start();
        this.btnDelete.setClickable(true);
        this.btnDelete.setImageResource(R.drawable.ic_close);
        this.btnDone.setVisibility(View.VISIBLE);
        this.btnDelete.setVisibility(View.VISIBLE);
        this.startRecordingTV.setVisibility(View.GONE);
    }

    private void handleAudioRecording() {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.voice_record_dialog_layout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        Utils.giveFullSizeToDialog(dialog);
        this.btnRecord = (ImageView) dialog.findViewById(R.id.btnRecord);
        this.btnDelete = (ImageButton) dialog.findViewById(R.id.btnDelete);
        this.btnDone = (ImageButton) dialog.findViewById(R.id.btnDone);
        this.tvTimer = (TextView) dialog.findViewById(R.id.tvTimer);
        this.waveformView = (WaveformView) dialog.findViewById(R.id.waveformView);
        this.startRecordingTV = (TextView) dialog.findViewById(R.id.startRecordingTV);
        boolean z = ContextCompat.checkSelfPermission(this, this.permissions[0]) == 0;
        this.permissionsGranted = z;
        if (!z) {
            ActivityCompat.requestPermissions(this, this.permissions, 200);
        }
        this.recorderTimer = new RecorderTimer(this);
        this.btnRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.viewon(view);
            }
        });
        this.btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.Dialogok(dialog, view);
            }
        });
        this.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.dialogviewof(dialog, view);
            }
        });
        dialog.show();
    }

    public void viewon(View view) {
        if (this.isPaused) {
            resumeRecorder();
        } else if (this.isRecording) {
            pauseRecorder();
        } else {
            startRecording();
        }
    }

    public void Dialogok(final Dialog dialog, View view) {
        stopRecorder();
        final Dialog dialog2 = new Dialog(this);
        dialog2.setContentView(R.layout.recording_name_layout);
        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        Utils.giveFullWidthToDialog(dialog2);
        final EditText editText = (EditText) dialog2.findViewById(R.id.recordingNameInp);
        ((ImageView) dialog2.findViewById(R.id.closeDialogIV)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                AddNoteActivity.audiorec(dialog2, dialog, view2);
            }
        });
        ((ImageView) dialog2.findViewById(R.id.doneDialogIV)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                AddNoteActivity.this.editText(editText, dialog2, dialog, view2);
            }
        });
        dialog2.show();
    }

    public static void audiorec(Dialog dialog, Dialog dialog2, View view) {
        dialog.dismiss();
        dialog2.dismiss();
    }

    public void editText(EditText editText, Dialog dialog, Dialog dialog2, View view) {
        String obj = editText.getText().toString();
        addViewForRecording(obj, "", this.dirPath + this.filename + ".mp3");
        dialog.dismiss();
        dialog2.dismiss();
    }

    public void dialogviewof(Dialog dialog, View view) {
        stopRecorder();
        new File(this.dirPath + this.filename + ".mp3");
        dialog.dismiss();
    }

    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 200) {
            try {
                this.permissionsGranted = iArr[0] == 0;
            } catch (ArrayIndexOutOfBoundsException e) {
                e.printStackTrace();
                return;
            }
        }
        if (i == 101 && iArr.length > 0 && iArr[0] == 0) {
            openCamera();
        }
    }

    private void setPlaneTheme() {
        this.binding.scrollView.setVisibility(View.GONE);
        this.binding.attachmentOptions.setVisibility(View.GONE);
        this.binding.toolbar.setVisibility(View.GONE);
        this.binding.parentLayout.setBackgroundColor(getResources().getColor(R.color.splash_bg_color));
        Utils.setStatusBarColor(R.color.splash_bg_color, this);
    }

    private void saveNotes() {
        this.binding.saveAnimation.setVisibility(View.VISIBLE);
        this.binding.saveAnimation.playAnimation();
        this.notes.setTitle(Html.toHtml(this.binding.titleInp.getText()));
        this.notes.setDesc(Html.toHtml(this.binding.descInp.getText()));
        this.notes.setDate(this.binding.date.getText().toString());
        this.notes.setTime(Utils.getCurrentTime());
        
        // Save both the mood resource ID and the emoji character
        this.notes.setMood(this.moodImgResource);
        
        // Ensure emoji is set (it should be set in handleEmojiSelected)
        if (this.notes.getEmoji() == null || this.notes.getEmoji().isEmpty()) {
            this.notes.setEmoji(this.selectedEmotionIcon);
        }
        
        String str = this.noteId;
        if (str != null) {
            this.db.updateNotes(this.notes, str);
            for (int i = 0; i < this.otherViewsIdList.size(); i++) {
                this.db.deleteOtherViews(this.otherViewsIdList.get(i));
            }
            this.otherViewsList.clear();
            saveNewOtherViews();
        } else {
            this.noteId = this.db.addNote(this.notes);
            saveNewOtherViews();
        }
        this.binding.saveAnimation.addAnimatorListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                AddNoteActivity.this.setResult(0);
                AddNoteActivity.this.finishAffinity();
                Intent intent = new Intent(AddNoteActivity.this, (Class<?>) MainActivity.class);
                intent.putExtra("rated", AppInformationUtils.isRated(AddNoteActivity.this));
                intent.putExtra("visited", true);
                AddNoteActivity.this.startActivity(intent);
            }
        });
    }

    private void saveNewOtherViews() {
        for (int i = 0; i < this.binding.otherViewsLayout.getChildCount(); i++) {
            View childAt = this.binding.otherViewsLayout.getChildAt(i);
            TextView textView = (TextView) childAt.findViewById(R.id.recordingNameTv);
            TextView textView2 = (TextView) childAt.findViewById(R.id.tvPathRecording);
            ImageView imageView = (ImageView) childAt.findViewById(R.id.newImageView);
            String html = Html.toHtml(((RichEditText) childAt.findViewById(R.id.newEditText)).getText());
            this.otherViews.setNoteId(this.noteId);
            if (textView != null) {
                Log.d("NotesTAG", "recording code is not null");
                this.otherViews.setRecordingName(textView.getText().toString());
                this.otherViews.setRecordingPath(textView2.getText().toString());
                this.otherViews.setRecordingDescription(html);
                this.otherViews.setViewResourceId(R.layout.new_recording_view);
                this.otherViews.setRecordingPath(textView2.getText().toString());
                this.otherViews.setImgCode(null);
                this.otherViews.setImgDescription(null);
            }
            if (imageView != null) {
                Log.d("NotesTAG", "image code is not null");
                imageView.setDrawingCacheEnabled(true);
                this.otherViews.setImgCode(ImageUtils.encodeTobase64(imageView.getDrawingCache()));
                this.otherViews.setImgDescription(html);
                this.otherViews.setViewResourceId(R.layout.new_image_view);
                this.otherViews.setRecordingName(null);
                this.otherViews.setRecordingPath(null);
                this.otherViews.setRecordingDescription(null);
                this.otherViews.setRecordingPath(null);
            }
            this.db.addOtherView(this.otherViews);
        }
    }

    public void emojiarr() {
        // Check if binding is valid
        if (binding == null) {
            Log.e("AddNoteActivity", "Binding is null in emojiarr");
            return;
        }
        
        // Create a simple dialog instead of balloon
        Dialog emojiDialog = new Dialog(this);
        emojiDialog.setContentView(R.layout.mood_dialog_layout);
        emojiDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        emojiDialog.setCancelable(true);
        
        // Find the RecyclerView in the dialog
        RecyclerView recyclerView = emojiDialog.findViewById(R.id.moodRecyclerView);
        if (recyclerView == null) {
            Log.e("AddNoteActivity", "RecyclerView not found in dialog layout");
            return;
        }
        
        // Set up grid layout for emojis (3 columns)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 3);
        recyclerView.setLayoutManager(gridLayoutManager);
        
        try {
            // Check if EmotionService was initialized properly
            if (emotionService == null) {
                Log.e("AddNoteActivity", "EmotionService not initialized, using fallback emoji");
                // Create a single fallback emotion
                List<Emotion> fallbackEmotions = new ArrayList<>();
                Emotion fallbackEmotion = new Emotion();
                fallbackEmotion.setId("fallback");
                fallbackEmotion.setDescription("Happy");
                fallbackEmotion.setIcon("😃");
                fallbackEmotion.setResourceId(R.drawable.m_exiting);
                fallbackEmotions.add(fallbackEmotion);
                
                // Use fallback emotion
                recyclerView.setAdapter(new EmojiGridAdapter(
                    this, 
                    fallbackEmotions, 
                    new EmojiGridAdapter.OnEmojiSelectedListener() {
            @Override
                        public void onEmojiSelected(Emotion emotion) {
                            handleEmojiSelected(emotion);
                            emojiDialog.dismiss();
                        }
                    }
                ));
            } else {
                // Fetch emotions from Firebase
                emotionService.fetchEmotions(new EmotionService.EmotionCallback() {
                    @Override
                    public void onSuccess(List<Emotion> fetchedEmotions) {
                        if (fetchedEmotions != null && !fetchedEmotions.isEmpty()) {
                            emotions = fetchedEmotions;
                            
                            // Log the fetched emotions
                            Log.d("AddNoteActivity", "Fetched " + emotions.size() + " emotions from Firebase");
                            for (Emotion e : emotions) {
                                Log.d("AddNoteActivity", "Firebase Emotion: " + e.getDescription() + " with icon: " + e.getIcon());
                            }
                            
                            // Update the adapter with fetched data
                            recyclerView.setAdapter(new EmojiGridAdapter(
                                AddNoteActivity.this, 
                                emotions, 
                                new EmojiGridAdapter.OnEmojiSelectedListener() {
                                    @Override
                                    public void onEmojiSelected(Emotion emotion) {
                                        handleEmojiSelected(emotion);
                                        emojiDialog.dismiss();
                                    }
                                }
                            ));
                            
                            // Auto-select the first emotion as default if this is a new note
                            if (noteId == null && emotions.size() > 0) {
                                Emotion firstEmotion = emotions.get(0);
                                handleEmojiSelected(firstEmotion);
                            }
                        } else {
                            // Create a single fallback emotion if Firebase returns empty list
                            List<Emotion> fallbackEmotions = new ArrayList<>();
                            Emotion fallbackEmotion = new Emotion();
                            fallbackEmotion.setId("fallback");
                            fallbackEmotion.setDescription("Happy");
                            fallbackEmotion.setIcon("😃");
                            fallbackEmotion.setResourceId(R.drawable.m_exiting);
                            fallbackEmotions.add(fallbackEmotion);
                            
                            // Use fallback emotion
                            recyclerView.setAdapter(new EmojiGridAdapter(
                                AddNoteActivity.this, 
                                fallbackEmotions, 
                                new EmojiGridAdapter.OnEmojiSelectedListener() {
                                    @Override
                                    public void onEmojiSelected(Emotion emotion) {
                                        handleEmojiSelected(emotion);
                                        emojiDialog.dismiss();
                                    }
                                }
                            ));
                            
                            // Auto-select the fallback emotion
                            handleEmojiSelected(fallbackEmotion);
                        }
                    }
                    
                    @Override
                    public void onError(String errorMessage) {
                        Log.e("AddNoteActivity", "Error fetching emotions: " + errorMessage);
                        
                        // Create a single fallback emotion on error
                        List<Emotion> fallbackEmotions = new ArrayList<>();
                        Emotion fallbackEmotion = new Emotion();
                        fallbackEmotion.setId("fallback");
                        fallbackEmotion.setDescription("Happy");
                        fallbackEmotion.setIcon("😃");
                        fallbackEmotion.setResourceId(R.drawable.m_exiting);
                        fallbackEmotions.add(fallbackEmotion);
                        
                        // Use fallback emotion
                        recyclerView.setAdapter(new EmojiGridAdapter(
                            AddNoteActivity.this, 
                            fallbackEmotions, 
                            new EmojiGridAdapter.OnEmojiSelectedListener() {
                                @Override
                                public void onEmojiSelected(Emotion emotion) {
                                    handleEmojiSelected(emotion);
                                    emojiDialog.dismiss();
            }
                            }
                        ));
                        
                        // Auto-select the fallback emotion
                        handleEmojiSelected(fallbackEmotion);
                    }
                });
            }
        } catch (Exception e) {
            Log.e("AddNoteActivity", "Exception in emojiarr: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Only show the dialog if it's an existing note or we're choosing a custom emoji
        // For new notes, we'll auto-select the first emotion without showing the dialog
        if (noteId != null) {
            emojiDialog.show();
        }
    }
    
    /**
     * Handle emoji selection
     */
    private void handleEmojiSelected(Emotion emotion) {
        selectedEmotion = emotion;
        selectedEmotionIcon = emotion.getIcon();
        
        Log.d("AddNoteActivity", "Emotion selected: " + 
              emotion.getDescription() + " with icon: " + emotion.getIcon());
        
        // Create a TextView to display the emoji
        TextView emojiTextView = new TextView(this);
        emojiTextView.setText(emotion.getIcon());
        emojiTextView.setTextSize(40); // Large size for clarity
        emojiTextView.setTextColor(Color.BLACK);
        
        // Create a bitmap from the TextView
        emojiTextView.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        emojiTextView.layout(0, 0, emojiTextView.getMeasuredWidth(), emojiTextView.getMeasuredHeight());
        
        Bitmap emojiBitmap = Bitmap.createBitmap(
            emojiTextView.getMeasuredWidth(),
            emojiTextView.getMeasuredHeight(),
            Bitmap.Config.ARGB_8888
        );
        
        Canvas canvas = new Canvas(emojiBitmap);
        emojiTextView.draw(canvas);
        
        // Set the bitmap to the ImageView
        binding.moodIV.setImageBitmap(emojiBitmap);
        
        // Store the emoji and resource ID for database
        if (emotion.getResourceId() != 0) {
            // Create a drawable for the emoji text and save it
            moodImgResource = emotion.getResourceId();
            notes.setMood(moodImgResource);
            notes.setEmoji(emotion.getIcon()); // Store the emoji text
        } else {
            // Default to happy face if no resource ID
            moodImgResource = R.drawable.m_exiting;
            notes.setMood(moodImgResource);
            notes.setEmoji("😃"); // Store default emoji
        }
        
        // Only show a toast if we're not auto-selecting the first emoji for a new note
        if (noteId != null) {
            // Show a toast to confirm selection
            Toast.makeText(this, 
                "Selected mood: " + emotion.getDescription(), 
                Toast.LENGTH_SHORT).show();
        }
    }

    private void setUpNewNoteData() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public final void run() {
                AddNoteActivity.this.emojiarr();
            }
        }, 500L);
        Intent intent = getIntent();
        String stringExtra = intent.getStringExtra("calendarFragmentDay");
        String stringExtra2 = intent.getStringExtra("calendarFragmentMonth");
        String stringExtra3 = intent.getStringExtra("calendarFragmentYear");
        if (stringExtra != null && stringExtra2 != null && stringExtra3 != null) {
            int parseInt = Integer.parseInt(stringExtra);
            int parseInt2 = Integer.parseInt(stringExtra2);
            int parseInt3 = Integer.parseInt(stringExtra3);
            this.currentDate = parseInt + "/" + parseInt2 + "/" + parseInt3;
        } else {
            Calendar calendar = Calendar.getInstance();
            int i = calendar.get(1);
            int i2 = calendar.get(5);
            this.currentDate = i2 + "/" + (calendar.get(2) + 1) + "/" + i;
        }
        this.binding.date.setText(this.currentDate);
    }

    private void initViewsWithPreviouseData() {
        DbHandler dbHandler = new DbHandler(this);
        this.otherViewsList = dbHandler.getOtherViewsWithId(this.noteId);
        Notes noteById = dbHandler.getNoteById(Integer.parseInt(this.noteId));
        this.binding.titleInp.setText(Html.fromHtml(noteById.getTitle()));
        this.binding.descInp.setText(Html.fromHtml(noteById.getDesc()));
        this.binding.date.setText(noteById.getDate());
        int mood = noteById.getMood();
        this.moodImgResource = mood;
        this.binding.moodIV.setImageResource(mood);

        for (int i = 0; i < this.otherViewsList.size(); i++) {
            if (this.otherViewsList.get(i).getViewResourceId() == R.layout.new_image_view) {
                addViewForImage(ImageUtils.decodeBase64(this.otherViewsList.get(i).getImgCode()), this.otherViewsList.get(i).getImgDescription());
            }
            if (this.otherViewsList.get(i).getViewResourceId() == R.layout.new_recording_view) {
                addViewForRecording(this.otherViewsList.get(i).getRecordingName(), this.otherViewsList.get(i).getRecordingDescription(), this.otherViewsList.get(i).getRecordingPath());
            }
            this.otherViewsIdList.add(String.valueOf(this.otherViewsList.get(i).getViewId()));
        }
    }


    public void askCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, "android.permission.CAMERA") != 0) {
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.CAMERA"}, 101);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        try {
            startActivityForResult(new Intent("android.media.action.IMAGE_CAPTURE"), 102);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, getResources().getString(R.string.no_camera_app_found), Toast.LENGTH_SHORT).show();
        } catch (Exception e2) {
            Toast.makeText(this, getResources().getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (AppInformationUtils.getPasswordEnabled(this) && this.showDialog && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            new LockDialogUtil(this).showDialog();
        }
    }

    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        this.showDialog = false;
        if (i2 != 0) {
            if (i == 200 && i2 == -1) {
                Uri data = intent.getData();
                addViewForImage(data);
                try {
                    this.bitmapList.add(MediaStore.Images.Media.getBitmap(getContentResolver(), data));
                    return;
                } catch (IOException e) {
                    e.printStackTrace();
                    return;
                }
            }
            if (i == 99 && i2 == -1 && intent != null) {
                Uri data2 = intent.getData();
                addViewForRecording(Utils.getNameFromURI(data2, this), "", String.valueOf(data2));
            } else if (i == 102 && i2 == -1) {
                Bitmap bitmap = (Bitmap) intent.getExtras().get("data");
                if (bitmap == null) {
                    Toast.makeText(this, getResources().getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                } else {
                    addViewForImage(bitmap, "");
                }
            }
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Utils.hideSoftKeyboard(this);
        Snackbar snackbar;
        if ((snackbar = this.snackbar) != null && snackbar.isShown()) {
            Snackbar snackbar2 = this.snackbar;
            if (snackbar2 != null && snackbar2.isShown()) {
                this.snackbar.dismiss();
                return;
            } else {
                if (this.popupTitle.isShowing()) {
                    this.popupTitle.dismiss();
                    return;
                }
                return;
            }
        }
        Snackbar snackbar22 = this.textEditingSnackbar;
        if (snackbar22 != null && snackbar22.isShown()) {
            this.textEditingSnackbar.dismiss();
        } else {
            setResult(-1, new Intent());
            finish();
        }
    }

    private void addViewForImage(Bitmap bitmap, String str) {
        final View inflate = getLayoutInflater().inflate(R.layout.new_image_view, (ViewGroup) null);
        for (int i = 0; i < this.binding.otherViewsLayout.getChildCount(); i++) {
            inflate.setTag(Integer.valueOf(i));
        }
        final RichEditText richEditText = (RichEditText) inflate.findViewById(R.id.newEditText);
        setFocusListener(richEditText);
        richEditText.setText(Html.fromHtml(str));
        richEditText.requestFocus();
        ImageUtils.loadBitmapByPicasso(this, bitmap, (ImageView) inflate.findViewById(R.id.newImageView));
        this.binding.otherViewsLayout.addView(inflate);
        ((ImageView) inflate.findViewById(R.id.closeIcon)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.richEditTextof(richEditText, inflate, view);
            }
        });
    }

    public void richEditTextof(RichEditText richEditText, View view, View view2) {
        String obj = richEditText.getText().toString();
        if (!obj.isEmpty()) {
            setTextToThePreviousView(obj, view);
        }
        richEditText.setOnFocusChangeListener(null);
        removeView(view);
    }

    private void addViewForImage(final Uri uri) {
        final View inflate = getLayoutInflater().inflate(R.layout.new_image_view, (ViewGroup) null);
        for (int i = 0; i < this.binding.otherViewsLayout.getChildCount(); i++) {
            inflate.setTag(Integer.valueOf(i));
        }
        final RichEditText richEditText = (RichEditText) inflate.findViewById(R.id.newEditText);
        setFocusListener(richEditText);
        richEditText.requestFocus();
        ImageView imageView = (ImageView) inflate.findViewById(R.id.newImageView);
        try {
            Picasso.get().load(uri).resize((int) getResources().getDimension(R.dimen.new_img_width), (int) getResources().getDimension(R.dimen.new_img_height)).into(imageView);
        } catch (Exception e) {
            e.printStackTrace();
        }
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.richEditTextviewof(uri, view);
            }
        });
        this.binding.otherViewsLayout.addView(inflate);
        ((ImageView) inflate.findViewById(R.id.closeIcon)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.richEditTextrich(richEditText, inflate, view);
            }
        });
    }

    public void richEditTextviewof(Uri uri, View view) {
        Intent intent = new Intent(this, (Class<?>) SingleImagePreviewActivity.class);
        intent.putExtra("url", uri.toString());
        startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
    }

    public void richEditTextrich(RichEditText richEditText, View view, View view2) {
        String obj = richEditText.getText().toString();
        if (!obj.isEmpty()) {
            setTextToThePreviousView(obj, view);
        }
        richEditText.setOnFocusChangeListener(null);
        removeView(view);
    }

    private void addViewForRecording(String str, String str2, final String str3) {
        final View inflate = getLayoutInflater().inflate(R.layout.new_recording_view, (ViewGroup) null);
        ((TextView) inflate.findViewById(R.id.tvPathRecording)).setText(str3);
        ((TextView) inflate.findViewById(R.id.recordingNameTv)).setText(str);
        final RichEditText richEditText = (RichEditText) inflate.findViewById(R.id.newEditText);
        setFocusListener(richEditText);
        richEditText.setText(Html.fromHtml(str2));
        this.binding.otherViewsLayout.addView(inflate);
        richEditText.requestFocus();
        ((Button) inflate.findViewById(R.id.btnPlayRecording)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.strviewr(str3, view);
            }
        });
        ((ImageView) inflate.findViewById(R.id.closeImageView)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                AddNoteActivity.this.richEditTexttext(richEditText, inflate, view);
            }
        });
    }

    public void strviewr(String str, View view) {
        Dialog dialog = new Dialog(this);
        this.audioPlayingDialog = dialog;
        dialog.setContentView(R.layout.recording_play_dialog_layout);
        this.audioPlayingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        MediaPlayer create = MediaPlayer.create(this, Uri.parse(str));
        this.mediaPlayer = create;
        if (create != null) {
            create.start();
            Utils.giveFullWidthToDialog(this.audioPlayingDialog);
            final ImageView imageView = (ImageView) this.audioPlayingDialog.findViewById(R.id.playIV);
            ((TextView) this.audioPlayingDialog.findViewById(R.id.durationRecordingTv)).setText(Utils.getPlayerDurationInFormat(this.mediaPlayer.getDuration()));
            final SeekBar seekBar = (SeekBar) this.audioPlayingDialog.findViewById(R.id.recordingProgress);
            seekBar.setMax(this.mediaPlayer.getDuration());
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onStartTrackingTouch(SeekBar seekBar2) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar2) {
                }

                @Override
                public void onProgressChanged(SeekBar seekBar2, int i, boolean z) {
                    MediaPlayer mediaPlayer = AddNoteActivity.this.mediaPlayer;
                    if (mediaPlayer != null) {
                        mediaPlayer.seekTo(i);
                    }
                }
            });
            new Timer().scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    MediaPlayer mediaPlayer = AddNoteActivity.this.mediaPlayer;
                    if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
                        return;
                    }
                    seekBar.setProgress(AddNoteActivity.this.mediaPlayer.getCurrentPosition());
                }
            }, 0L, 900L);
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view2) {
                    MediaPlayer mediaPlayer = AddNoteActivity.this.mediaPlayer;
                    if (mediaPlayer != null) {
                        if (mediaPlayer.isPlaying()) {
                            AddNoteActivity.this.mediaPlayer.pause();
                            imageView.setImageResource(R.drawable.ic_play);
                        } else {
                            AddNoteActivity.this.mediaPlayer.start();
                            imageView.setImageResource(R.drawable.ic_pause);
                        }
                    }
                }
            });
            ((ImageView) this.audioPlayingDialog.findViewById(R.id.closeDialogIv)).setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view2) {
                    AddNoteActivity.this.audioPlayingDialogdis(view2);
                }
            });
            this.mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public final void onCompletion(MediaPlayer mediaPlayer) {
                    AddNoteActivity.adviewre(imageView, seekBar, mediaPlayer);
                }
            });
            this.audioPlayingDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public final void onDismiss(DialogInterface dialogInterface) {
                    AddNoteActivity.this.dialogInterfaceref(dialogInterface);
                }
            });
            this.audioPlayingDialog.show();
        }
    }

    public void audioPlayingDialogdis(View view) {
        this.audioPlayingDialog.dismiss();
    }

    public static void adviewre(ImageView imageView, SeekBar seekBar, MediaPlayer mediaPlayer) {
        imageView.setImageResource(R.drawable.ic_play);
        seekBar.setProgress(0);
    }

    public void dialogInterfaceref(DialogInterface dialogInterface) {
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                this.mediaPlayer.stop();
            }
            this.mediaPlayer.reset();
            this.mediaPlayer = null;
        }
    }

    public void richEditTexttext(RichEditText richEditText, View view, View view2) {
        String obj = richEditText.getText().toString();
        if (!obj.isEmpty()) {
            setTextToThePreviousView(obj, view);
        }
        removeView(view);
        richEditText.setOnFocusChangeListener(null);
    }

    private void setTextToThePreviousView(String str, View view) {
        ViewGroup viewGroup = (ViewGroup) view.getParent();
        int indexOfChild = viewGroup.indexOfChild(view);
        int i = indexOfChild - 1;
        if (i >= 0) {
            RichEditText richEditText = (RichEditText) viewGroup.getChildAt(i).findViewById(R.id.newEditText);
            if (richEditText != null) {
                richEditText.setText(richEditText.getText().toString() + "\n" + str);
                return;
            }
            String valueOf = String.valueOf(Html.fromHtml(this.binding.descInp.getText().toString()));
            this.binding.descInp.setText(valueOf + "<br>" + str);
            return;
        }
        if (indexOfChild == 0) {
            this.binding.descInp.setText(Html.fromHtml(((Object) this.binding.descInp.getText()) + Html.toHtml(((RichEditText) view.findViewById(R.id.newEditText)).getText())));
        }
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        Snackbar snackbar;
        try {
            if (motionEvent.getAction() == 0 && (snackbar = this.snackbar) != null && snackbar.isShown()) {
                Rect rect = new Rect();
                this.snackbar.getView().getHitRect(rect);
                if (!rect.contains((int) motionEvent.getX(), (int) motionEvent.getY())) {
                    this.snackbar.dismiss();
                    this.snackbar = null;
                }
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            e.printStackTrace();
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override
    public void onPause() {
        super.onPause();
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            this.mediaPlayer.pause();
        }
        if (this.isRecording) {
            pauseRecorder();
        }
        this.showDialog = true;
    }

    private void removeView(View view) {
        this.binding.otherViewsLayout.removeView(view);
    }

    @Override
    public void onTimerTick(String str) {
        this.tvTimer.setText(str);
        this.waveformView.addAmplitude(this.recorder.getMaxAmplitude());
    }
}