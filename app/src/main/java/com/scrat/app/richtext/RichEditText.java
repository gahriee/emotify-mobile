package com.scrat.app.richtext;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.Editable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BulletSpan;
import android.text.style.QuoteSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.URLSpan;
import android.text.style.UnderlineSpan;
import android.util.AttributeSet;
import android.widget.EditText;

import com.example.Moodtracker.R;
import com.scrat.app.richtext.span.MyBulletSpan;
import com.scrat.app.richtext.span.MyImgSpan;
import com.scrat.app.richtext.span.MyQuoteSpan;
import com.scrat.app.richtext.span.MyURLSpan;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;


@SuppressLint("AppCompatCustomView")
public class RichEditText extends EditText implements TextWatcher {
    public static final int FORMAT_BOLD = 1;
    public static final int FORMAT_BULLET = 5;
    public static final int FORMAT_ITALIC = 2;
    public static final int FORMAT_LINK = 7;
    public static final int FORMAT_QUOTE = 6;
    public static final int FORMAT_STRIKETHROUGH = 4;
    public static final int FORMAT_UNDERLINED = 3;
    private int bulletColor;
    private int bulletGapWidth;
    private int bulletRadius;
    private int historyCursor;
    private boolean historyEnable;
    private List<Editable> historyList;
    private int historySize;
    private boolean historyWorking;
    private SpannableStringBuilder inputBefore;
    private Editable inputLast;
    private int linkColor;
    private boolean linkUnderline;
    private int quoteColor;
    private int quoteGapWidth;
    private int quoteStripeWidth;

    public RichEditText(Context context) {
        super(context);
        this.bulletColor = 0;
        this.bulletRadius = 0;
        this.bulletGapWidth = 0;
        this.historyEnable = true;
        this.historySize = 100;
        this.linkColor = 0;
        this.linkUnderline = true;
        this.quoteColor = 0;
        this.quoteStripeWidth = 0;
        this.quoteGapWidth = 0;
        this.historyList = new LinkedList();
        this.historyWorking = false;
        this.historyCursor = 0;
        init(null);
    }

    public RichEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.bulletColor = 0;
        this.bulletRadius = 0;
        this.bulletGapWidth = 0;
        this.historyEnable = true;
        this.historySize = 100;
        this.linkColor = 0;
        this.linkUnderline = true;
        this.quoteColor = 0;
        this.quoteStripeWidth = 0;
        this.quoteGapWidth = 0;
        this.historyList = new LinkedList();
        this.historyWorking = false;
        this.historyCursor = 0;
        init(attrs);
    }

    public RichEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.bulletColor = 0;
        this.bulletRadius = 0;
        this.bulletGapWidth = 0;
        this.historyEnable = true;
        this.historySize = 100;
        this.linkColor = 0;
        this.linkUnderline = true;
        this.quoteColor = 0;
        this.quoteStripeWidth = 0;
        this.quoteGapWidth = 0;
        this.historyList = new LinkedList();
        this.historyWorking = false;
        this.historyCursor = 0;
        init(attrs);
    }

    public RichEditText(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.bulletColor = 0;
        this.bulletRadius = 0;
        this.bulletGapWidth = 0;
        this.historyEnable = true;
        this.historySize = 100;
        this.linkColor = 0;
        this.linkUnderline = true;
        this.quoteColor = 0;
        this.quoteStripeWidth = 0;
        this.quoteGapWidth = 0;
        this.historyList = new LinkedList();
        this.historyWorking = false;
        this.historyCursor = 0;
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        TypedArray array = getContext().obtainStyledAttributes(attrs, R.styleable.RichEditText);
        this.bulletColor = array.getColor(R.styleable.RichEditText_bulletColor, 0);
        this.bulletRadius = array.getDimensionPixelSize(R.styleable.RichEditText_bulletRadius, 0);
        this.bulletGapWidth = array.getDimensionPixelSize(R.styleable.RichEditText_bulletGapWidth, 0);
        this.historyEnable = array.getBoolean(R.styleable.RichEditText_historyEnable, true);
        this.historySize = array.getInt(R.styleable.RichEditText_historySize, 100);
        this.linkColor = array.getColor(R.styleable.RichEditText_linkColor, 0);
        this.linkUnderline = array.getBoolean(R.styleable.RichEditText_linkUnderline, true);
        this.quoteColor = array.getColor(R.styleable.RichEditText_quoteColor, 0);
        this.quoteStripeWidth = array.getDimensionPixelSize(R.styleable.RichEditText_quoteStripeWidth, 0);
        this.quoteGapWidth = array.getDimensionPixelSize(R.styleable.RichEditText_quoteCapWidth, 0);
        array.recycle();
        if (this.historyEnable && this.historySize <= 0) {
            throw new IllegalArgumentException("historySize must > 0");
        }
    }

    @Override 
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        addTextChangedListener(this);
    }

    @Override 
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeTextChangedListener(this);
    }

    public void bold(boolean valid) {
        if (valid) {
            styleValid(1, getSelectionStart(), getSelectionEnd());
        } else {
            styleInvalid(1, getSelectionStart(), getSelectionEnd());
        }
    }

    public void italic(boolean valid) {
        if (valid) {
            styleValid(2, getSelectionStart(), getSelectionEnd());
        } else {
            styleInvalid(2, getSelectionStart(), getSelectionEnd());
        }
    }

    protected void styleValid(int style, int start, int end) {
        switch (style) {
            case 0:
            case 1:
            case 2:
            case 3:
                if (start >= end) {
                    return;
                }
                getEditableText().setSpan(new StyleSpan(style), start, end, 33);
                return;
            default:
                return;
        }
    }

    protected void styleInvalid(int style, int start, int end) {
        switch (style) {
            case 0:
            case 1:
            case 2:
            case 3:
                if (start >= end) {
                    return;
                }
                StyleSpan[] spans = (StyleSpan[]) getEditableText().getSpans(start, end, StyleSpan.class);
                List<Part> list = new ArrayList<>();
                for (StyleSpan span : spans) {
                    if (span.getStyle() == style) {
                        list.add(new Part(getEditableText().getSpanStart(span), getEditableText().getSpanEnd(span)));
                        getEditableText().removeSpan(span);
                    }
                }
                for (Part part : list) {
                    if (part.isValid()) {
                        if (part.getStart() < start) {
                            styleValid(style, part.getStart(), start);
                        }
                        if (part.getEnd() > end) {
                            styleValid(style, end, part.getEnd());
                        }
                    }
                }
                return;
            default:
                return;
        }
    }

    protected boolean containStyle(int style, int start, int end) {
        switch (style) {
            case 0:
            case 1:
            case 2:
            case 3:
                if (start > end) {
                    return false;
                }
                if (start == end) {
                    if (start - 1 < 0 || start + 1 > getEditableText().length()) {
                        return false;
                    }
                    StyleSpan[] before = (StyleSpan[]) getEditableText().getSpans(start - 1, start, StyleSpan.class);
                    StyleSpan[] after = (StyleSpan[]) getEditableText().getSpans(start, start + 1, StyleSpan.class);
                    return before.length > 0 && after.length > 0 && before[0].getStyle() == style && after[0].getStyle() == style;
                }
                StringBuilder builder = new StringBuilder();
                for (int i = start; i < end; i++) {
                    StyleSpan[] spans = (StyleSpan[]) getEditableText().getSpans(i, i + 1, StyleSpan.class);
                    int length = spans.length;
                    int i2 = 0;
                    while (true) {
                        if (i2 < length) {
                            StyleSpan span = spans[i2];
                            if (span.getStyle() != style) {
                                i2++;
                            } else {
                                builder.append(getEditableText().subSequence(i, i + 1).toString());
                            }
                        }
                    }
                }
                return getEditableText().subSequence(start, end).toString().equals(builder.toString());
            default:
                return false;
        }
    }

    public void image(final Uri uri, final int maxWidth) {



















    }

    public void image(Uri uri, Bitmap pic) {
        SpannableString ss = new SpannableString(" \n");
        MyImgSpan span = new MyImgSpan(getContext(), pic, uri);
        ss.setSpan(span, 0, 1, 33);
        int start = getSelectionStart();
        getEditableText().insert(start, ss);
    }

    public void underline(boolean valid) {
        if (valid) {
            underlineValid(getSelectionStart(), getSelectionEnd());
        } else {
            underlineInvalid(getSelectionStart(), getSelectionEnd());
        }
    }

    protected void underlineValid(int start, int end) {
        if (start >= end) {
            return;
        }
        getEditableText().setSpan(new UnderlineSpan(), start, end, 33);
    }

    protected void underlineInvalid(int start, int end) {
        if (start >= end) {
            return;
        }
        UnderlineSpan[] spans = (UnderlineSpan[]) getEditableText().getSpans(start, end, UnderlineSpan.class);
        List<Part> list = new ArrayList<>();
        for (UnderlineSpan span : spans) {
            list.add(new Part(getEditableText().getSpanStart(span), getEditableText().getSpanEnd(span)));
            getEditableText().removeSpan(span);
        }
        for (Part part : list) {
            if (part.isValid()) {
                if (part.getStart() < start) {
                    underlineValid(part.getStart(), start);
                }
                if (part.getEnd() > end) {
                    underlineValid(end, part.getEnd());
                }
            }
        }
    }

    protected boolean containUnderline(int start, int end) {
        if (start > end) {
            return false;
        }
        if (start == end) {
            if (start - 1 < 0 || start + 1 > getEditableText().length()) {
                return false;
            }
            UnderlineSpan[] before = (UnderlineSpan[]) getEditableText().getSpans(start - 1, start, UnderlineSpan.class);
            UnderlineSpan[] after = (UnderlineSpan[]) getEditableText().getSpans(start, start + 1, UnderlineSpan.class);
            return before.length > 0 && after.length > 0;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (((UnderlineSpan[]) getEditableText().getSpans(i, i + 1, UnderlineSpan.class)).length > 0) {
                builder.append(getEditableText().subSequence(i, i + 1).toString());
            }
        }
        return getEditableText().subSequence(start, end).toString().equals(builder.toString());
    }

    public void strikethrough(boolean valid) {
        if (valid) {
            strikethroughValid(getSelectionStart(), getSelectionEnd());
        } else {
            strikethroughInvalid(getSelectionStart(), getSelectionEnd());
        }
    }

    protected void strikethroughValid(int start, int end) {
        if (start >= end) {
            return;
        }
        getEditableText().setSpan(new StrikethroughSpan(), start, end, 33);
    }

    protected void strikethroughInvalid(int start, int end) {
        if (start >= end) {
            return;
        }
        StrikethroughSpan[] spans = (StrikethroughSpan[]) getEditableText().getSpans(start, end, StrikethroughSpan.class);
        List<Part> list = new ArrayList<>();
        for (StrikethroughSpan span : spans) {
            list.add(new Part(getEditableText().getSpanStart(span), getEditableText().getSpanEnd(span)));
            getEditableText().removeSpan(span);
        }
        for (Part part : list) {
            if (part.isValid()) {
                if (part.getStart() < start) {
                    strikethroughValid(part.getStart(), start);
                }
                if (part.getEnd() > end) {
                    strikethroughValid(end, part.getEnd());
                }
            }
        }
    }

    protected boolean containStrikethrough(int start, int end) {
        if (start > end) {
            return false;
        }
        if (start == end) {
            if (start - 1 < 0 || start + 1 > getEditableText().length()) {
                return false;
            }
            StrikethroughSpan[] before = (StrikethroughSpan[]) getEditableText().getSpans(start - 1, start, StrikethroughSpan.class);
            StrikethroughSpan[] after = (StrikethroughSpan[]) getEditableText().getSpans(start, start + 1, StrikethroughSpan.class);
            return before.length > 0 && after.length > 0;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (((StrikethroughSpan[]) getEditableText().getSpans(i, i + 1, StrikethroughSpan.class)).length > 0) {
                builder.append(getEditableText().subSequence(i, i + 1).toString());
            }
        }
        return getEditableText().subSequence(start, end).toString().equals(builder.toString());
    }

    public void bullet(boolean valid) {
        if (valid) {
            bulletValid();
        } else {
            bulletInvalid();
        }
    }

    protected void bulletValid() {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        for (int i = 0; i < lines.length; i++) {
            if (!containBullet(i)) {
                int lineStart = 0;
                for (int j = 0; j < i; j++) {
                    lineStart = lines[j].length() + lineStart + 1;
                }
                int lineEnd = lines[i].length() + lineStart;
                if (lineStart < lineEnd) {
                    int bulletStart = 0;
                    int bulletEnd = 0;
                    if (lineStart <= getSelectionStart() && getSelectionEnd() <= lineEnd) {
                        bulletStart = lineStart;
                        bulletEnd = lineEnd;
                    } else if (getSelectionStart() <= lineStart && lineEnd <= getSelectionEnd()) {
                        bulletStart = lineStart;
                        bulletEnd = lineEnd;
                    }
                    if (bulletStart < bulletEnd) {
                        getEditableText().setSpan(new MyBulletSpan(this.bulletColor, this.bulletRadius, this.bulletGapWidth), bulletStart, bulletEnd, 33);
                    }
                }
            }
        }
    }

    protected void bulletInvalid() {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        for (int i = 0; i < lines.length; i++) {
            if (containBullet(i)) {
                int lineStart = 0;
                for (int j = 0; j < i; j++) {
                    lineStart = lines[j].length() + lineStart + 1;
                }
                int lineEnd = lines[i].length() + lineStart;
                if (lineStart < lineEnd) {
                    int bulletStart = 0;
                    int bulletEnd = 0;
                    if (lineStart <= getSelectionStart() && getSelectionEnd() <= lineEnd) {
                        bulletStart = lineStart;
                        bulletEnd = lineEnd;
                    } else if (getSelectionStart() <= lineStart && lineEnd <= getSelectionEnd()) {
                        bulletStart = lineStart;
                        bulletEnd = lineEnd;
                    }
                    if (bulletStart < bulletEnd) {
                        BulletSpan[] spans = (BulletSpan[]) getEditableText().getSpans(bulletStart, bulletEnd, BulletSpan.class);
                        for (BulletSpan span : spans) {
                            getEditableText().removeSpan(span);
                        }
                    }
                }
            }
        }
    }

    protected boolean containBullet() {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            int lineStart = 0;
            for (int j = 0; j < i; j++) {
                lineStart = lines[j].length() + lineStart + 1;
            }
            int lineEnd = lines[i].length() + lineStart;
            if (lineStart < lineEnd) {
                if (lineStart <= getSelectionStart() && getSelectionEnd() <= lineEnd) {
                    list.add(Integer.valueOf(i));
                } else if (getSelectionStart() <= lineStart && lineEnd <= getSelectionEnd()) {
                    list.add(Integer.valueOf(i));
                }
            }
        }
        for (Integer i2 : list) {
            if (!containBullet(i2.intValue())) {
                return false;
            }
        }
        return true;
    }

    protected boolean containBullet(int index) {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        if (index < 0 || index >= lines.length) {
            return false;
        }
        int start = 0;
        for (int i = 0; i < index; i++) {
            start = lines[i].length() + start + 1;
        }
        int end = lines[index].length() + start;
        if (start >= end) {
            return false;
        }
        BulletSpan[] spans = (BulletSpan[]) getEditableText().getSpans(start, end, BulletSpan.class);
        return spans.length > 0;
    }

    public void quote(boolean valid) {
        if (valid) {
            quoteValid();
        } else {
            quoteInvalid();
        }
    }

    protected void quoteValid() {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        for (int i = 0; i < lines.length; i++) {
            if (!containQuote(i)) {
                int lineStart = 0;
                for (int j = 0; j < i; j++) {
                    lineStart = lines[j].length() + lineStart + 1;
                }
                int lineEnd = lines[i].length() + lineStart;
                if (lineStart < lineEnd) {
                    int quoteStart = 0;
                    int quoteEnd = 0;
                    if (lineStart <= getSelectionStart() && getSelectionEnd() <= lineEnd) {
                        quoteStart = lineStart;
                        quoteEnd = lineEnd;
                    } else if (getSelectionStart() <= lineStart && lineEnd <= getSelectionEnd()) {
                        quoteStart = lineStart;
                        quoteEnd = lineEnd;
                    }
                    if (quoteStart < quoteEnd) {
                        getEditableText().setSpan(new MyQuoteSpan(this.quoteColor, this.quoteStripeWidth, this.quoteGapWidth), quoteStart, quoteEnd, 33);
                    }
                }
            }
        }
    }

    protected void quoteInvalid() {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        for (int i = 0; i < lines.length; i++) {
            if (containQuote(i)) {
                int lineStart = 0;
                for (int j = 0; j < i; j++) {
                    lineStart = lines[j].length() + lineStart + 1;
                }
                int lineEnd = lines[i].length() + lineStart;
                if (lineStart < lineEnd) {
                    int quoteStart = 0;
                    int quoteEnd = 0;
                    if (lineStart <= getSelectionStart() && getSelectionEnd() <= lineEnd) {
                        quoteStart = lineStart;
                        quoteEnd = lineEnd;
                    } else if (getSelectionStart() <= lineStart && lineEnd <= getSelectionEnd()) {
                        quoteStart = lineStart;
                        quoteEnd = lineEnd;
                    }
                    if (quoteStart < quoteEnd) {
                        QuoteSpan[] spans = (QuoteSpan[]) getEditableText().getSpans(quoteStart, quoteEnd, QuoteSpan.class);
                        for (QuoteSpan span : spans) {
                            getEditableText().removeSpan(span);
                        }
                    }
                }
            }
        }
    }

    protected boolean containQuote() {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            int lineStart = 0;
            for (int j = 0; j < i; j++) {
                lineStart = lines[j].length() + lineStart + 1;
            }
            int lineEnd = lines[i].length() + lineStart;
            if (lineStart < lineEnd) {
                if (lineStart <= getSelectionStart() && getSelectionEnd() <= lineEnd) {
                    list.add(Integer.valueOf(i));
                } else if (getSelectionStart() <= lineStart && lineEnd <= getSelectionEnd()) {
                    list.add(Integer.valueOf(i));
                }
            }
        }
        for (Integer i2 : list) {
            if (!containQuote(i2.intValue())) {
                return false;
            }
        }
        return true;
    }

    protected boolean containQuote(int index) {
        String[] lines = TextUtils.split(getEditableText().toString(), "\n");
        if (index < 0 || index >= lines.length) {
            return false;
        }
        int start = 0;
        for (int i = 0; i < index; i++) {
            start = lines[i].length() + start + 1;
        }
        int end = lines[index].length() + start;
        if (start >= end) {
            return false;
        }
        QuoteSpan[] spans = (QuoteSpan[]) getEditableText().getSpans(start, end, QuoteSpan.class);
        return spans.length > 0;
    }

    public void link(String link) {
        link(link, getSelectionStart(), getSelectionEnd());
    }

    public void link(String link, int start, int end) {
        if (link != null && !TextUtils.isEmpty(link.trim())) {
            linkValid(link, start, end);
        } else {
            linkInvalid(start, end);
        }
    }

    protected void linkValid(String link, int start, int end) {
        if (start >= end) {
            return;
        }
        linkInvalid(start, end);
        getEditableText().setSpan(new MyURLSpan(link, this.linkColor, this.linkUnderline), start, end, 33);
    }

    protected void linkInvalid(int start, int end) {
        if (start >= end) {
            return;
        }
        URLSpan[] spans = (URLSpan[]) getEditableText().getSpans(start, end, URLSpan.class);
        for (URLSpan span : spans) {
            getEditableText().removeSpan(span);
        }
    }

    protected boolean containLink(int start, int end) {
        if (start > end) {
            return false;
        }
        if (start == end) {
            if (start - 1 < 0 || start + 1 > getEditableText().length()) {
                return false;
            }
            URLSpan[] before = (URLSpan[]) getEditableText().getSpans(start - 1, start, URLSpan.class);
            URLSpan[] after = (URLSpan[]) getEditableText().getSpans(start, start + 1, URLSpan.class);
            return before.length > 0 && after.length > 0;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (((URLSpan[]) getEditableText().getSpans(i, i + 1, URLSpan.class)).length > 0) {
                builder.append(getEditableText().subSequence(i, i + 1).toString());
            }
        }
        return getEditableText().subSequence(start, end).toString().equals(builder.toString());
    }

    @Override 
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
        if (!this.historyEnable || this.historyWorking) {
            return;
        }
        this.inputBefore = new SpannableStringBuilder(text);
    }

    @Override 
    public void onTextChanged(CharSequence text, int start, int before, int count) {
    }

    @Override 
    public void afterTextChanged(Editable text) {
        if (!this.historyEnable || this.historyWorking) {
            return;
        }
        this.inputLast = new SpannableStringBuilder(text);
        if (text != null && text.toString().equals(this.inputBefore.toString())) {
            return;
        }
        if (this.historyList.size() >= this.historySize) {
            this.historyList.remove(0);
        }
        this.historyList.add(this.inputBefore);
        this.historyCursor = this.historyList.size();
    }

    public void redo() {
        if (!redoValid()) {
            return;
        }
        this.historyWorking = true;
        if (this.historyCursor < this.historyList.size() - 1) {
            int i = this.historyCursor + 1;
            this.historyCursor = i;
            setText(this.historyList.get(i));
        } else {
            this.historyCursor = this.historyList.size();
            setText(this.inputLast);
        }
        setSelection(getEditableText().length());
        this.historyWorking = false;
    }

    public void undo() {
        if (!undoValid()) {
            return;
        }
        this.historyWorking = true;
        int i = this.historyCursor - 1;
        this.historyCursor = i;
        setText(this.historyList.get(i));
        setSelection(getEditableText().length());
        this.historyWorking = false;
    }

    public boolean redoValid() {
        if (!this.historyEnable || this.historySize <= 0 || this.historyList.size() <= 0 || this.historyWorking) {
            return false;
        }
        return this.historyCursor < this.historyList.size() - 1 || (this.historyCursor >= this.historyList.size() - 1 && this.inputLast != null);
    }

    public boolean undoValid() {
        return this.historyEnable && this.historySize > 0 && !this.historyWorking && this.historyList.size() > 0 && this.historyCursor > 0;
    }

    public void clearHistory() {
        List<Editable> list = this.historyList;
        if (list != null) {
            list.clear();
        }
    }

    public boolean contains(int format) {
        switch (format) {
            case 1:
                return containStyle(1, getSelectionStart(), getSelectionEnd());
            case 2:
                return containStyle(2, getSelectionStart(), getSelectionEnd());
            case 3:
                return containUnderline(getSelectionStart(), getSelectionEnd());
            case 4:
                return containStrikethrough(getSelectionStart(), getSelectionEnd());
            case 5:
                return containBullet();
            case 6:
                return containQuote();
            case 7:
                return containLink(getSelectionStart(), getSelectionEnd());
            default:
                return false;
        }
    }




    protected void switchToKnifeStyle(Editable editable, int start, int end) {
        char c;
        BulletSpan[] bulletSpans = (BulletSpan[]) editable.getSpans(start, end, BulletSpan.class);
        int length = bulletSpans.length;
        int i = 0;
        while (true) {
            c = '\n';
            if (i >= length) {
                break;
            }
            BulletSpan span = bulletSpans[i];
            int spanStart = editable.getSpanStart(span);
            int spanEnd = editable.getSpanEnd(span);
            int spanEnd2 = (spanEnd <= 0 || spanEnd >= editable.length() || editable.charAt(spanEnd) != '\n') ? spanEnd : spanEnd - 1;
            editable.removeSpan(span);
            editable.setSpan(new MyBulletSpan(this.bulletColor, this.bulletRadius, this.bulletGapWidth), spanStart, spanEnd2, 33);
            i++;
        }
        QuoteSpan[] quoteSpans = (QuoteSpan[]) editable.getSpans(start, end, QuoteSpan.class);
        int length2 = quoteSpans.length;
        int i2 = 0;
        while (i2 < length2) {
            QuoteSpan span2 = quoteSpans[i2];
            int spanStart2 = editable.getSpanStart(span2);
            int spanEnd3 = editable.getSpanEnd(span2);
            int spanEnd4 = (spanEnd3 <= 0 || spanEnd3 >= editable.length() || editable.charAt(spanEnd3) != c) ? spanEnd3 : spanEnd3 - 1;
            editable.removeSpan(span2);
            editable.setSpan(new MyQuoteSpan(this.quoteColor, this.quoteStripeWidth, this.quoteGapWidth), spanStart2, spanEnd4, 33);
            i2++;
            c = '\n';
        }
        URLSpan[] urlSpans = (URLSpan[]) editable.getSpans(start, end, URLSpan.class);
        for (URLSpan span3 : urlSpans) {
            int spanStart3 = editable.getSpanStart(span3);
            int spanEnd5 = editable.getSpanEnd(span3);
            editable.removeSpan(span3);
            editable.setSpan(new MyURLSpan(span3.getURL(), this.linkColor, this.linkUnderline), spanStart3, spanEnd5, 33);
        }
    }
}
