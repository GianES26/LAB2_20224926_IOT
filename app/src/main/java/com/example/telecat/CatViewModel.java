package com.example.telecat;

import android.graphics.Bitmap;

import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class CatViewModel extends ViewModel {
    public ArrayList<Bitmap> bitmaps = new ArrayList<>();
    public long startTime;
    public long totalMs;
    public int currentIndex;
    public boolean imagesLoaded = false;
}