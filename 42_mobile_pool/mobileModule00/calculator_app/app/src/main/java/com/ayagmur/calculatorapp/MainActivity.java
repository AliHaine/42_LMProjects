package com.ayagmur.calculatorapp;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import com.udojava.evalex.Expression;

public class MainActivity extends Activity {

    private static final int MAX_EXPRESSION_LENGTH = 512;

    private String expression = "";
    private TextView expressionView;
    private TextView resultView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expressionView = findViewById(R.id.expression);
        resultView = findViewById(R.id.result);
        GridLayout keypad = findViewById(R.id.keypad);
        for (int i = 0; i < keypad.getChildCount(); i++) {
            Button key = (Button) keypad.getChildAt(i);
            key.setOnClickListener(view -> onKeyPressed(key.getText().toString()));
        }
    }

    private void onKeyPressed(String key) {
        Log.d("Calculator", key);
        switch (key) {
            case "AC":
                expression = "";
                setDisplay(resultView, "0");
                break;
            case "C":
                if (!expression.isEmpty()) expression = expression.substring(0, expression.length() - 1);
                break;
            case "=":
                setDisplay(resultView, expression.isEmpty() ? "0" : calculate());
                return;
            default:
                if (expression.length() < MAX_EXPRESSION_LENGTH) expression += key;
                break;
        }
        setDisplay(expressionView, expression.isEmpty() ? "0" : expression);
    }

    private void setDisplay(TextView display, String text) {
        display.setText(text);
        HorizontalScrollView scroll = (HorizontalScrollView) display.getParent();
        scroll.post(() -> scroll.scrollTo(display.getRight(), 0));
    }

    private String calculate() {
        try {
            Expression calculation = new Expression(expression).setPrecision(Math.max(34, expression.length()));
            return calculation.eval().stripTrailingZeros().toPlainString();
        } catch (RuntimeException e) {
            return "Error";
        }
    }
}