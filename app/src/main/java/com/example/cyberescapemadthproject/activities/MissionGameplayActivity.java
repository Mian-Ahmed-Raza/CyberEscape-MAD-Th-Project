package com.example.cyberescapemadthproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.MissionQuestion;

import java.util.List;

/**
 * MissionGameplayActivity executes interactive escape-room scenarios with options, hints, and scoring.
 */
public class MissionGameplayActivity extends AppCompatActivity {

    private long missionId;
    private DatabaseHelper dbHelper;
    private List<MissionQuestion> questionList;
    private int currentQuestionIndex = 0;
    private int correctAnswersCount = 0;

    private TextView tvMissionProgress, tvQuestionText, tvHintBox, tvExplanationBox;
    private RadioGroup rgOptions;
    private RadioButton rbOptionA, rbOptionB, rbOptionC, rbOptionD;
    private Button btnHint, btnSubmitAnswer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_gameplay);

        dbHelper = DatabaseHelper.getInstance(this);
        missionId = getIntent().getLongExtra("MISSION_ID", 1);

        tvMissionProgress = findViewById(R.id.tvMissionProgress);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvHintBox = findViewById(R.id.tvHintBox);
        tvExplanationBox = findViewById(R.id.tvExplanationBox);

        rgOptions = findViewById(R.id.rgOptions);
        rbOptionA = findViewById(R.id.rbOptionA);
        rbOptionB = findViewById(R.id.rbOptionB);
        rbOptionC = findViewById(R.id.rbOptionC);
        rbOptionD = findViewById(R.id.rbOptionD);

        btnHint = findViewById(R.id.btnHint);
        btnSubmitAnswer = findViewById(R.id.btnSubmitAnswer);

        questionList = dbHelper.getMissionQuestions(missionId);

        if (questionList == null || questionList.isEmpty()) {
            Toast.makeText(this, "No scenarios found for this mission.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayQuestion();

        btnHint.setOnClickListener(v -> {
            if (currentQuestionIndex < questionList.size()) {
                String hint = questionList.get(currentQuestionIndex).getHintText();
                if (hint != null && !hint.isEmpty()) {
                    tvHintBox.setText("💡 Hint: " + hint);
                    tvHintBox.setVisibility(View.VISIBLE);
                }
            }
        });

        btnSubmitAnswer.setOnClickListener(v -> checkAnswerAndProceed());
    }

    private void displayQuestion() {
        if (currentQuestionIndex >= questionList.size()) return;

        MissionQuestion q = questionList.get(currentQuestionIndex);

        tvMissionProgress.setText("Scenario " + (currentQuestionIndex + 1) + " / " + questionList.size());
        tvQuestionText.setText(q.getQuestionText());

        rbOptionA.setText("A) " + q.getOptionA());
        rbOptionB.setText("B) " + q.getOptionB());
        rbOptionC.setText("C) " + q.getOptionC());
        rbOptionD.setText("D) " + q.getOptionD());

        rgOptions.clearCheck();
        tvHintBox.setVisibility(View.GONE);
        tvExplanationBox.setVisibility(View.GONE);

        btnSubmitAnswer.setText("Submit Answer");
    }

    private void checkAnswerAndProceed() {
        if (currentQuestionIndex >= questionList.size()) return;

        int selectedId = rgOptions.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer option.", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedOption = "A";
        if (selectedId == R.id.rbOptionB) selectedOption = "B";
        else if (selectedId == R.id.rbOptionC) selectedOption = "C";
        else if (selectedId == R.id.rbOptionD) selectedOption = "D";

        MissionQuestion q = questionList.get(currentQuestionIndex);
        if (selectedOption.equalsIgnoreCase(q.getCorrectAnswer())) {
            correctAnswersCount++;
            Toast.makeText(this, "Correct Choice!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Incorrect. Check explanation.", Toast.LENGTH_SHORT).show();
        }

        currentQuestionIndex++;
        if (currentQuestionIndex < questionList.size()) {
            displayQuestion();
        } else {
            // Mission completed -> Go to Results
            Intent intent = new Intent(MissionGameplayActivity.this, MissionResultsActivity.class);
            intent.putExtra("MISSION_ID", missionId);
            intent.putExtra("SCORE", correctAnswersCount);
            intent.putExtra("TOTAL", questionList.size());
            startActivity(intent);
            finish();
        }
    }
}
