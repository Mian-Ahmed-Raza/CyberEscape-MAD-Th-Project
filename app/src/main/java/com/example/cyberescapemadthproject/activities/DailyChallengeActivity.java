package com.example.cyberescapemadthproject.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.DailyChallenge;
import com.example.cyberescapemadthproject.utils.SessionManager;
import com.example.cyberescapemadthproject.utils.XPManager;

/**
 * DailyChallengeActivity presents the date-matched daily security question.
 */
public class DailyChallengeActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private DailyChallenge daily;
    private long userId;

    private TextView tvDailyTitle, tvDailyDesc, tvQuestionText;
    private RadioGroup rgDailyOptions;
    private RadioButton rbDailyA, rbDailyB, rbDailyC, rbDailyD;
    private Button btnSubmitDaily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_challenge);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        ImageView btnBack = findViewById(R.id.btnBack);
        tvDailyTitle = findViewById(R.id.tvDailyTitle);
        tvDailyDesc = findViewById(R.id.tvDailyDesc);
        tvQuestionText = findViewById(R.id.tvQuestionText);

        rgDailyOptions = findViewById(R.id.rgDailyOptions);
        rbDailyA = findViewById(R.id.rbDailyA);
        rbDailyB = findViewById(R.id.rbDailyB);
        rbDailyC = findViewById(R.id.rbDailyC);
        rbDailyD = findViewById(R.id.rbDailyD);

        btnSubmitDaily = findViewById(R.id.btnSubmitDaily);

        btnBack.setOnClickListener(v -> finish());

        loadDailyChallenge();

        btnSubmitDaily.setOnClickListener(v -> submitDailyAnswer());
    }

    private void loadDailyChallenge() {
        if (userId <= 0) return;

        daily = dbHelper.getTodayDailyChallenge(userId);
        if (daily == null) {
            Toast.makeText(this, "No daily challenge available for today.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDailyTitle.setText(daily.getTitle());
        tvDailyDesc.setText(daily.getDescription());
        tvQuestionText.setText(daily.getQuestionText());

        rbDailyA.setText("A) " + daily.getOptionA());
        rbDailyB.setText("B) " + daily.getOptionB());
        rbDailyC.setText("C) " + daily.getOptionC());
        rbDailyD.setText("D) " + daily.getOptionD());

        if (daily.isCompleted()) {
            btnSubmitDaily.setText("Completed (Reward Claimed)");
            btnSubmitDaily.setEnabled(false);
            btnSubmitDaily.setAlpha(0.6f);
        }
    }

    private void submitDailyAnswer() {
        if (daily == null || daily.isCompleted()) return;

        int selectedId = rgDailyOptions.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer option.", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedOption = "A";
        if (selectedId == R.id.rbDailyB) selectedOption = "B";
        else if (selectedId == R.id.rbDailyC) selectedOption = "C";
        else if (selectedId == R.id.rbDailyD) selectedOption = "D";

        if (selectedOption.equalsIgnoreCase(daily.getCorrectAnswer())) {
            boolean success = dbHelper.markDailyChallengeCompleted(userId, daily.getDailyId());
            if (success) {
                XPManager.awardXp(this, userId, daily.getXpReward());
                Toast.makeText(this, "Correct! +" + daily.getXpReward() + " XP Earned!", Toast.LENGTH_LONG).show();

                btnSubmitDaily.setText("Completed (Reward Claimed)");
                btnSubmitDaily.setEnabled(false);
                btnSubmitDaily.setAlpha(0.6f);
            }
        } else {
            Toast.makeText(this, "Incorrect answer. Try reviewing the lesson material!", Toast.LENGTH_LONG).show();
        }
    }
}
