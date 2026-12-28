package com.ayagmur.ex01;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

public class MainActivity extends Activity {

    boolean helloWorld = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TextView text = findViewById(R.id.display_text);
        findViewById(R.id.print_button).setOnClickListener(v -> {
            Log.d("Ex01", "Button pressed");
            helloWorld = !helloWorld;
            text.setText(!helloWorld ? R.string.display_text : R.string.hello_world);
        });
    }
}