package com.example.cyberescapemadthproject.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.utils.SessionManager;
import com.example.cyberescapemadthproject.utils.XPManager;

/**
 * QuizResultsActivity calculates score accuracy and awards XP for challenge quizzes.
 * Centralized badge unlocking is handled automatically via XPManager.
 */
public class QuizResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_results);

        int score = getIntent().getIntExtra("SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL", 1);

        TextView tvQuizScore = findViewById(R.id.tvQuizScore);
        TextView tvQuizXp = findViewById(R.id.tvQuizXp);
        Button btnDoneQuiz = findViewById(R.id.btnDoneQuiz);

        tvQuizScore.setText("Score: " + score + " / " + total + " Correct");

        int xpEarned = score * 15; // 15 XP per correct answer
        tvQuizXp.setText("+" + xpEarned + " XP Earned");

        SessionManager sessionManager = new SessionManager(this);
        long userId = sessionManager.getUserId();

        if (userId > 0) {
            DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
            dbHelper.saveChallengeResult(userId, score, total, xpEarned);

            if (xpEarned > 0) {
                XPManager.awardXp(this, userId, xpEarned);
            } else {
                // If 0 XP earned, still evaluate badges (e.g. Challenge Champion for perfect score)
                XPManager.checkAndAwardBadges(this, userId);
            }
        }

        btnDoneQuiz.setOnClickListener(v -> finish());
    }
}
