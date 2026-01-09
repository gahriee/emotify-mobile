package com.example.Moodtracker.Themes;


public class AppTheme {
  int bannerImg;
  int bgColor;
  int bgImg;
  int introImg;
  boolean isDark;
  int themeColor;

    public AppTheme(int i, int i2, int i3, int i4, int i5, boolean z) {
        this.bgImg = i;
        this.bannerImg = i2;
        this.themeColor = i4;
        this.isDark = z;
        this.bgColor = i5;
        this.introImg = i3;
    }

    public int getBgImg() {
        return this.bgImg;
    }

    public int getBannerImg() {
        return this.bannerImg;
    }

    public int getThemeColor() {
        return this.themeColor;
    }

    public int getBgColor() {
        return this.bgColor;
    }

    public boolean isDark() {
        return this.isDark;
    }

}
