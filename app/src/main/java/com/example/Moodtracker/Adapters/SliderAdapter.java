package com.example.Moodtracker.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.viewpager.widget.PagerAdapter;
import com.example.Moodtracker.R;
import com.example.Moodtracker.Utils.ImageUtils;
import java.util.ArrayList;


public class SliderAdapter extends PagerAdapter {
    Context context;
    ArrayList<String> imagesList;

    @Override
    public boolean isViewFromObject(View view, Object obj) {
        return view == obj;
    }

    public SliderAdapter(ArrayList<String> arrayList, Context context) {
        this.imagesList = arrayList;
        this.context = context;
    }

    @Override
    public int getCount() {
        return this.imagesList.size();
    }

    @Override
    public Object instantiateItem(ViewGroup viewGroup, int i) {
        View inflate = ((LayoutInflater) this.context.getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.images_sliding_item, viewGroup, false);
        viewGroup.addView(inflate);
        ((ImageView) inflate.findViewById(R.id.listSlidingImg)).setImageBitmap(ImageUtils.decodeBase64(this.imagesList.get(i)));
        return inflate;
    }

    @Override
    public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
        viewGroup.removeView((ViewGroup) obj);
    }
}
