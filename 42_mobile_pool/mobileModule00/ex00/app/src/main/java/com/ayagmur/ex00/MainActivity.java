package com.ayagmur.ex00;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        findViewById(R.id.print_button).setOnClickListener(
                view -> Log.d("Ex00", "Button pressed"));
    }
}
