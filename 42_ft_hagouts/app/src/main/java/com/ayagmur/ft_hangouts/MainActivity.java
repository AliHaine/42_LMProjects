package com.ayagmur.ft_hangouts;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import com.ayagmur.ft_hangouts.ui.BaseActivity;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Bleu");
        menu.add(0, 2, 0, "Rose");
        menu.add(0, 3, 0, "Vert");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 1:
                saveHeaderColor(Color.parseColor("#3F51B5"));
                return true;
            case 2:
                saveHeaderColor(Color.parseColor("#E91E63"));
                return true;
            case 3:
                saveHeaderColor(Color.parseColor("#2E7D32"));
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}