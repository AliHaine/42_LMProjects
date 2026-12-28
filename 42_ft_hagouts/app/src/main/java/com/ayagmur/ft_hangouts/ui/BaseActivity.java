package com.ayagmur.ft_hangouts.ui;

import android.app.ActionBar;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.widget.Toast;

import com.ayagmur.ft_hangouts.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BaseActivity extends Activity {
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
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setBackgroundDrawable(new ColorDrawable(color));
        }
        getWindow().setStatusBarColor(color);
    }

    protected void registerInternalReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter, getPackageName() + ".permission.INTERNAL_BROADCAST", null);
        }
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
            Toast.makeText(this, getString(R.string.toast_last_background, formatted), Toast.LENGTH_LONG).show();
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
