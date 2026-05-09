package com.example.caculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.mariuszgromada.math.mxparser.Expression;

public class MainActivity extends AppCompatActivity {

    private TextView editTextText;
    private TextView lastExpression;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.constrainlayout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        editTextText = findViewById(R.id.textViewResult);
        lastExpression = findViewById(R.id.lastexpression);
        setButtonClickListeners();

    }
    private void setButtonClickListeners() {
        int[] buttonIds = {R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4, R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9, R.id.buttonDot, R.id.buttonAC, R.id.buttonAdd, R.id.buttonSubtract, R.id.buttonMultiply, R.id.buttonDivide, R.id.buttonPercent, R.id.buttonParentheses, R.id.buttonEqual, R.id.buttonBack};
        for (int buttonId : buttonIds) {
            Button button = findViewById(buttonId);
            button.setOnClickListener(this::onButtonClick);
        }
    }
    private void onButtonClick(View view) {
        Button button = (Button) view;
        String buttonText = button.getText().toString();
        switch (buttonText) {
            case "=":
                calculateResult();
                break;
            case "()":
                handleParentheses();
                break;
            case "⌫":
                removeLastInput();
                break;
            case "AC":
                clearInput();
                break;
            default:
                appendInput(buttonText);
                break;
        }
    }
    private void appendInput(String input) {
        editTextText.setText(editTextText.getText().toString() + input);
    }
    private void removeLastInput() {
        String s = editTextText.getText().toString();
        if (!s.isEmpty()) {
            editTextText.setText(s.substring(0, s.length() - 1));
        }
    }
    private boolean isOpenParentheses = false;
    private void clearInput() {
        editTextText.setText("");
        isOpenParentheses = false;

    }


    private void handleParentheses() {
        if (isOpenParentheses) {
            appendInput(")");
            isOpenParentheses = false;
        } else {
            appendInput("(");
            isOpenParentheses = true;
        }
    }
    private void calculateResult() {
        try {
            String expression = editTextText.getText().toString();
            Expression expressionEval = new Expression(expression);
            //làm tròn kết quả đến 6 chữ số thập phân
            double result = expressionEval.calculate();
            if (result == (long) result) {
                editTextText.setText(String.format("%d", (long) result));
            } else {
                editTextText.setText(String.format("%.3f", result).replaceAll("0+$", "").replaceAll("\\.$", ""));
            }
            isOpenParentheses = false;
            lastExpression.setText(expression);

        } catch (Exception e) {
            editTextText.setText("Error");
        }
    }
}