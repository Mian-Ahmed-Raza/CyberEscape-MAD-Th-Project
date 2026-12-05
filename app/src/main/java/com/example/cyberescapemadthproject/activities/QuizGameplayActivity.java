package com.example.cyberescapemadthproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.Challenge;

import java.util.List;
import java.util.Locale;

/**
 * QuizGameplayActivity runs Multiple-Choice and True/False cybersecurity quizzes with countdown timer.
 */
public class QuizGameplayActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private List<Challenge> challengeList;
    private int currentQuestionIndex = 0;
    private int correctCount = 0;
    private CountDownTimer countDownTimer;

    private TextView tvQuizProgress, tvTimer, tvQuestionText;
    private RadioGroup rgQuizOptions;
    private RadioButton rbQuizA, rbQuizB, rbQuizC, rbQuizD;
    private Button btnSubmitQuizAnswer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_gameplay);

        dbHelper = DatabaseHelper.getInstance(this);

        tvQuizProgress = findViewById(R.id.tvQuizProgress);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestionText = findViewById(R.id.tvQuestionText);

        rgQuizOptions = findViewById(R.id.rgQuizOptions);
        rbQuizA = findViewById(R.id.rbQuizA);
        rbQuizB = findViewById(R.id.rbQuizB);
        rbQuizC = findViewById(R.id.rbQuizC);
        rbQuizD = findViewById(R.id.rbQuizD);

        btnSubmitQuizAnswer = findViewById(R.id.btnSubmitQuizAnswer);

        challengeList = dbHelper.getAllChallenges();

        if (challengeList == null || challengeList.isEmpty()) {
            Toast.makeText(this, "No quiz questions available.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayQuestion();

        btnSubmitQuizAnswer.setOnClickListener(v -> checkAnswerAndNext());
    }

    private void displayQuestion() {
        if (currentQuestionIndex >= challengeList.size()) return;

        Challenge c = challengeList.get(currentQuestionIndex);

        tvQuizProgress.setText("Question " + (currentQuestionIndex + 1) + " / " + challengeList.size());
        tvQuestionText.setText(c.getQuestionText());

        rbQuizA.setText("A) " + c.getOptionA());
        rbQuizB.setText("B) " + c.getOptionB());

        if (c.getOptionC() != null && !c.getOptionC().isEmpty()) {
            rbQuizC.setText("C) " + c.getOptionC());
            rbQuizC.setVisibility(View.VISIBLE);
        } else {
            rbQuizC.setVisibility(View.GONE);
        }

        if (c.getOptionD() != null && !c.getOptionD().isEmpty()) {
            rbQuizD.setText("D) " + c.getOptionD());
            rbQuizD.setVisibility(View.VISIBLE);
        } else {
            rbQuizD.setVisibility(View.GONE);
        }

        rgQuizOptions.clearCheck();
        startTimer();
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                tvTimer.setText(String.format(Locale.getDefault(), "⏱️ %ds", secondsLeft));
            }

            @Override
            public void onFinish() {
                Toast.makeText(QuizGameplayActivity.this, "Time's up for this question!", Toast.LENGTH_SHORT).show();
                checkAnswerAndNext();
            }
        }.start();
    }

    private void checkAnswerAndNext() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        if (currentQuestionIndex < challengeList.size()) {
            int selectedId = rgQuizOptions.getCheckedRadioButtonId();
            String selectedOption = "A";
            if (selectedId == R.id.rbQuizB) selectedOption = "B";
            else if (selectedId == R.id.rbQuizC) selectedOption = "C";
            else if (selectedId == R.id.rbQuizD) selectedOption = "D";

            Challenge c = challengeList.get(currentQuestionIndex);
            if (selectedId != -1 && selectedOption.equalsIgnoreCase(c.getCorrectAnswer())) {
                correctCount++;
            }
        }

        currentQuestionIndex++;
        if (currentQuestionIndex < challengeList.size()) {
            displayQuestion();
        } else {
            Intent intent = new Intent(QuizGameplayActivity.this, QuizResultsActivity.class);
            intent.putExtra("SCORE", correctCount);
            intent.putExtra("TOTAL", challengeList.size());
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
