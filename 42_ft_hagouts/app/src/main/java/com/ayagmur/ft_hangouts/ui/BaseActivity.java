package com.ayagmur.ft_hangouts.ui;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BaseActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "ft_hangouts_prefs";
    private static final String KEY_HEADER_COLOR = "header_color";

    private static int startedActivities = 0;
    private static long backgroundTimestamp = 0;

    protected int getSavedHeaderColor() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt(KEY_HEADER_COLOR, Color.parseColor("#3F51B5"));
    }

    protected void saveHeaderColor(int color) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putInt(KEY_HEADER_COLOR, color)
                .apply();
        applyHeaderColor();
    }

    protected void applyHeaderColor() {
        int color = getSavedHeaderColor();
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setBackgroundDrawable(new ColorDrawable(color));
        }
        getWindow().setStatusBarColor(color);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyHeaderColor();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (startedActivities == 0 && backgroundTimestamp > 0) {
            String formatted = new SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    .format(new Date(backgroundTimestamp));
            Toast.makeText(this, "Background since " + formatted, Toast.LENGTH_LONG).show();
            backgroundTimestamp = 0;
        }
        startedActivities++;
    }

    @Override
    protected void onStop() {
        super.onStop();
        startedActivities--;
        if (startedActivities == 0 && !isChangingConfigurations()) {
            backgroundTimestamp = System.currentTimeMillis();
        }
    }
}
