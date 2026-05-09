package com.example.quiz;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.*;

public class Quiz extends AppCompatActivity {
    private TextView questionTextView;
    private Button optionButton1, optionButton2, optionButton3, optionButton4;
    private Button BackButton, NextButton;
    private int index =0;
    private  List<Question> questionList= new ArrayList<>();
    private  int score =0;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        NextButton = findViewById(R.id.nextButton);
        BackButton = findViewById(R.id.backButton);
        questionTextView = findViewById(R.id.questionTextView);
        optionButton1 = findViewById(R.id.optionButton1);
        optionButton2 = findViewById(R.id.optionButton2);
        optionButton3 = findViewById(R.id.optionButton3);
        optionButton4 = findViewById(R.id.optionButton4);

        // Initial UI state while questions are loading
        questionTextView.setText("Đang tải câu hỏi...");
        disableOptions();
        NextButton.setEnabled(false);
        BackButton.setEnabled(false);
        updateNavigationButtons();

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
        new Thread(() -> {
            questionList = db.questionDao().getAllQuestions();

            runOnUiThread(() -> {
                if (questionList == null || questionList.isEmpty()) {
                    questionTextView.setText("Không có câu hỏi.");
                    NextButton.setVisibility(View.INVISIBLE);
                    BackButton.setVisibility(View.INVISIBLE);
                    disableOptions();
                    return;
                }
                index = 0;
                score = 0;
                NextButton.setEnabled(true);
                BackButton.setEnabled(true);
                showQuestion(questionList.get(index));
                updateNavigationButtons();
            });

        }).start();

        BackButton.setOnClickListener(v -> {
            if (questionList == null || questionList.isEmpty()) return;
            if(index>0){
                index--;
                showQuestion(questionList.get(index));
                updateNavigationButtons();
            }
        });
        NextButton.setOnClickListener(v -> {
            if (questionList == null || questionList.isEmpty()) return;
            if(index<questionList.size()-1){
                index++;
                showQuestion(questionList.get(index));
                updateNavigationButtons();

            }else{
                // Quiz end logic here
                questionTextView.setText("Quiz Over! Your score: " + score);
                optionButton1.setVisibility(View.INVISIBLE);
                optionButton2.setVisibility(View.INVISIBLE);
                optionButton3.setVisibility(View.INVISIBLE);
                optionButton4.setVisibility(View.INVISIBLE);
                NextButton.setVisibility(View.INVISIBLE);
                BackButton.setVisibility(View.INVISIBLE);
            }

        });
        optionButton1.setOnClickListener(optionClickListener);
        optionButton2.setOnClickListener(optionClickListener);
        optionButton3.setOnClickListener(optionClickListener);
        optionButton4.setOnClickListener(optionClickListener);


    }

    private void updateNavigationButtons() {
        BackButton.setVisibility(index <= 0 ? View.INVISIBLE : View.VISIBLE);
        if (questionList == null || questionList.isEmpty()) {
            NextButton.setText("Next");
            return;
        }
        NextButton.setText(index >= questionList.size() - 1 ? "Finish" : "Next");
    }

    private void showQuestion(Question question) {
        if (question == null) {
            questionTextView.setText("Câu hỏi không hợp lệ.");
            disableOptions();
            return;
        }

        resetOptionColors();

        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> options;
        try {
            options = new Gson().fromJson(question.options, type);
        } catch (Exception e) {
            options = null;
        }

        questionTextView.setText(question.content != null ? question.content : "");

        if (options == null || options.size() < 4) {
            optionButton1.setText("-");
            optionButton2.setText("-");
            optionButton3.setText("-");
            optionButton4.setText("-");
            disableOptions();
            return;
        }

        optionButton1.setText(options.get(0));
        optionButton2.setText(options.get(1));
        optionButton3.setText(options.get(2));
        optionButton4.setText(options.get(3));
        enableOptions();
    }


    Button.OnClickListener optionClickListener = v -> {
        if (questionList == null || questionList.isEmpty()) return;
        if (index < 0 || index >= questionList.size()) return;

        Button clickedButton = (Button) v;
        Question currentQuestion = questionList.get(index);

        if (currentQuestion != null && clickedButton.getText().toString().equals(currentQuestion.answer)) {
            clickedButton.setBackgroundColor(Color.GREEN);
            score++;
        } else {
            clickedButton.setBackgroundColor(Color.RED);
        }

        // disable sau khi chọn
        disableOptions();
    };
    private void disableOptions() {
        optionButton1.setEnabled(false);
        optionButton2.setEnabled(false);
        optionButton3.setEnabled(false);
        optionButton4.setEnabled(false);
    }

    private void enableOptions() {
        optionButton1.setEnabled(true);
        optionButton2.setEnabled(true);
        optionButton3.setEnabled(true);
        optionButton4.setEnabled(true);
    }
    private void resetOptionColors() {
        int defaultColor = ContextCompat.getColor(this, R.color.default_button);
        optionButton1.setBackgroundColor(defaultColor);
        optionButton2.setBackgroundColor(defaultColor);
        optionButton3.setBackgroundColor(defaultColor);
        optionButton4.setBackgroundColor(defaultColor);
    }








}