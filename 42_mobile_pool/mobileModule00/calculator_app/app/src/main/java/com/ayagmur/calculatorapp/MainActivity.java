package com.ayagmur.calculatorapp;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.GridLayout;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        GridLayout keypad = findViewById(R.id.keypad);
        for (int i = 0; i < keypad.getChildCount(); i++) {
            Button key = (Button) keypad.getChildAt(i);
            key.setOnClickListener(view -> Log.d("Calculator", key.getText().toString()));
        }
    }
}