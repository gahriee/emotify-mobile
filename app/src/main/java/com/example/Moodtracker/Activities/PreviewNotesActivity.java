package com.example.Moodtracker.Activities;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;


import com.example.Moodtracker.R;
import com.example.Moodtracker.DatabaseClasses.DbHandler;
import com.example.Moodtracker.DatabaseClasses.Entities.Favourites;
import com.example.Moodtracker.DatabaseClasses.Entities.Notes;
import com.example.Moodtracker.DatabaseClasses.Entities.OtherViews;
import com.example.Moodtracker.Utils.AppInformationUtils;
import com.example.Moodtracker.Utils.ImageUtils;
import com.example.Moodtracker.Utils.LockDialogUtil;
import com.example.Moodtracker.Utils.Utils;
import com.example.Moodtracker.databinding.ActivityPreviewNotesBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import demo.ads.GoogleAds;


public class PreviewNotesActivity extends AppCompatActivity {
    Dialog audioPlayingDialog;
    ActivityPreviewNotesBinding binding;
    DbHandler dbHandler;
    MediaPlayer mediaPlayer;
    Notes notes;
    String notesId;
    int position;
    List<Notes> notesList = new ArrayList();
    List<View> viewList = new ArrayList();
    List<OtherViews> otherViewsList = new ArrayList();
    boolean isPlaying = false;
    ArrayList<String> imagesCodesList = new ArrayList<>();
    private boolean showDialog = true;

    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ActivityPreviewNotesBinding inflate = ActivityPreviewNotesBinding.inflate(getLayoutInflater());
        this.binding = inflate;
        setContentView(inflate.getRoot());

               if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        Utils.makeTransparentStatusBar(this);

        this.position = getIntent().getIntExtra("position", 0);
        this.notesId = getIntent().getStringExtra("notesId");
        DbHandler dbHandler = new DbHandler(this);
        this.dbHandler = dbHandler;
        this.notesList = dbHandler.getAllNotes();
        this.otherViewsList = this.dbHandler.getOtherViewsWithId(this.notesId);
        this.notes = this.dbHandler.getNoteById(Integer.parseInt(this.notesId));
        setUpData();
        if (this.dbHandler.getFavWithNoteId(this.notesId).size() > 0) {
            this.binding.favBtn.setImageResource(R.drawable.star);
        } else {
            this.binding.favBtn.setImageResource(R.drawable.ic_bordered);
        }
        this.binding.favBtn.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                PreviewNotesActivity.this.dialogInterfaceviewod(view);
            }
        });
        this.binding.editBtn.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                PreviewNotesActivity.this.dialogInterfaceviewon(view);
            }
        });
        this.binding.cancelBtn.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                PreviewNotesActivity.this.onBackPressedview(view);
            }
        });
        this.binding.deleteBtn.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                PreviewNotesActivity.this.viewons(view);
            }
        });
    }

    @SuppressLint("WrongConstant")
    public void dialogInterfaceviewod(View view) {
        if (this.dbHandler.getFavWithNoteId(this.notesId).size() > 0) {
            DbHandler dbHandler = this.dbHandler;
            dbHandler.deleteFav(String.valueOf(dbHandler.getFavWithNoteId(this.notesId).get(0).getId()));
            this.binding.favBtn.setImageResource(R.drawable.ic_bordered);
            Toast.makeText(this, getResources().getString(R.string.removed_from_fav), Toast.LENGTH_SHORT).show();
            return;
        }
        Favourites favourites = new Favourites();
        favourites.setNotesId(this.notesId);
        this.dbHandler.addFavourite(favourites);
        this.binding.favBtn.setImageResource(R.drawable.star);
        Toast.makeText(this, getResources().getString(R.string.saved_to_fav), Toast.LENGTH_SHORT).show();
    }

    public void dialogInterfaceviewon(View view) {
        Intent intent = new Intent(this, (Class<?>) AddNoteActivity.class);
        intent.putExtra("notesId", String.valueOf(this.notesId));
        intent.putExtra("position", this.position);
        startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
    }

    public void onBackPressedview(View view) {
        onBackPressed();
    }

    public void viewons(View view) {

        onBackPressed();
    }

    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && i == 222) {
            this.showDialog = false;
        }
    }

    @Override 
    public void onPause() {
        super.onPause();
        this.showDialog = true;
    }

    @Override 
    protected void onRestart() {
        super.onRestart();
        if (AppInformationUtils.getPasswordEnabled(this) && this.showDialog && !AppInformationUtils.getPasswordInformation(this).isEmpty()) {
            new LockDialogUtil(this).showDialog();
        }
    }




    @Override 
    public void onBackPressed() {
        super.onBackPressed();
        setResult(-1, new Intent());
        finish();
    }

    private void setUpData() {
        this.notesList = this.dbHandler.getAllNotes();
        Notes notes = this.notes;
        if (notes != null) {
            this.binding.date.setText(notes.getDate());
            this.binding.titleTv.setText(Html.fromHtml(this.notes.getTitle()));
            this.binding.descTv.setText(Html.fromHtml(this.notes.getDesc()));
            this.binding.moodIV.setImageResource(this.notes.getMood());
            for (int i = 0; i < this.otherViewsList.size(); i++) {
                if (this.otherViewsList.get(i).getViewResourceId() == R.layout.new_image_view) {
                    this.imagesCodesList.add(this.otherViewsList.get(i).getImgCode());
                    addViewForImage(this.otherViewsList.get(i).getImgCode(), this.otherViewsList.get(i).getImgDescription(), this.imagesCodesList.size() - 1);
                }
                if (this.otherViewsList.get(i).getViewResourceId() == R.layout.new_recording_view) {
                    addViewForRecording(this.otherViewsList.get(i).getRecordingName(), this.otherViewsList.get(i).getRecordingDescription(), this.otherViewsList.get(i).getRecordingPath());
                }
            }
        }
    }

    private void addViewForImage(String str, String str2, final int i) {
        View inflate = getLayoutInflater().inflate(R.layout.new_image_view_for_preview, (ViewGroup) null);
        ((TextView) inflate.findViewById(R.id.newEditText)).setText(Html.fromHtml(str2));
        ((ImageView) inflate.findViewById(R.id.newImageView)).setImageBitmap(ImageUtils.decodeBase64(str));
        this.binding.inputArea.addView(inflate);
        inflate.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                PreviewNotesActivity.this.viewimges(i, view);
            }
        });
        this.viewList.add(inflate);
    }

    public void viewimges(int i, View view) {
        Intent intent = new Intent(this, (Class<?>) ImagesSliderActivity.class);
        intent.putExtra("id", this.notesId);
        intent.putExtra("position", i);
        startActivityForResult(intent, Utils.PASSWORD_REJECT_CODE);
    }

    private void addViewForRecording(final String str, String str2, final String str3) {
        View inflate = getLayoutInflater().inflate(R.layout.recording_view_for_preview, (ViewGroup) null);
        ((TextView) inflate.findViewById(R.id.recordingNameTv)).setText(str);
        this.viewList.add(inflate);
        this.binding.inputArea.addView(inflate);
        ((TextView) inflate.findViewById(R.id.newEditText)).setText(Html.fromHtml(str2));
        ((Button) inflate.findViewById(R.id.btnPlayRecording)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                PreviewNotesActivity.this.str_previews(str, str3, view);
            }
        });
    }

    public void str_previews(String str, String str2, View view) {
        Dialog dialog = new Dialog(this);
        this.audioPlayingDialog = dialog;
        dialog.setContentView(R.layout.recording_play_dialog_layout);
        this.audioPlayingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        ((TextView) this.audioPlayingDialog.findViewById(R.id.recordingNameTv)).setText(str);
        MediaPlayer create = MediaPlayer.create(this, Uri.parse(str2));
        this.mediaPlayer = create;
        if (create != null) {
            create.start();
            Utils.giveFullWidthToDialog(this.audioPlayingDialog);
            final ImageView imageView = (ImageView) this.audioPlayingDialog.findViewById(R.id.playIV);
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
                    PreviewNotesActivity.this.mediaPlayer.seekTo(i);
                }
            });
            new Timer().scheduleAtFixedRate(new TimerTask() { 
                @Override 
                public void run() {
                    MediaPlayer mediaPlayer = PreviewNotesActivity.this.mediaPlayer;
                    if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
                        return;
                    }
                    seekBar.setProgress(PreviewNotesActivity.this.mediaPlayer.getCurrentPosition());
                }
            }, 0L, 900L);
            imageView.setOnClickListener(new View.OnClickListener() { 
                @Override 
                public  void onClick(View view2) {
                    PreviewNotesActivity.this.imageView_work(imageView, view2);
                }
            });
            ((ImageView) this.audioPlayingDialog.findViewById(R.id.closeDialogIv)).setOnClickListener(new View.OnClickListener() { 
                @Override 
                public  void onClick(View view2) {
                    PreviewNotesActivity.this.audioPlayingDialog_ons(view2);
                }
            });
            this.mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { 
                @Override 
                public  void onCompletion(MediaPlayer mediaPlayer) {
                    PreviewNotesActivity.forrec(imageView, seekBar, mediaPlayer);
                }
            });
            this.audioPlayingDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { 
                @Override 
                public  void onDismiss(DialogInterface dialogInterface) {
                    PreviewNotesActivity.this.playing(dialogInterface);
                }
            });
            this.audioPlayingDialog.show();
        }
    }

    public void imageView_work(ImageView imageView, View view) {
        if (this.mediaPlayer.isPlaying()) {
            this.mediaPlayer.pause();
            imageView.setImageResource(R.drawable.ic_play);
        } else {
            this.mediaPlayer.start();
            imageView.setImageResource(R.drawable.ic_pause);
        }
    }

    public void audioPlayingDialog_ons(View view) {
        this.audioPlayingDialog.dismiss();
    }

    public static void forrec(ImageView imageView, SeekBar seekBar, MediaPlayer mediaPlayer) {
        imageView.setImageResource(R.drawable.ic_play);
        seekBar.setProgress(0);
    }

    public void playing(DialogInterface dialogInterface) {
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                this.mediaPlayer.stop();
            }
            this.mediaPlayer.reset();
            this.mediaPlayer = null;
        }
    }
}
