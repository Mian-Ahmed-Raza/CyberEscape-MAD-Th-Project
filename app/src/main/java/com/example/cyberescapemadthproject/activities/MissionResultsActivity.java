package com.example.cyberescapemadthproject.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.Mission;
import com.example.cyberescapemadthproject.utils.SessionManager;
import com.example.cyberescapemadthproject.utils.XPManager;

import java.util.List;

/**
 * MissionResultsActivity displays score summaries and processes XP rewards for completed escape-room missions.
 */
public class MissionResultsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_results);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        long missionId = getIntent().getLongExtra("MISSION_ID", 1);
        int score = getIntent().getIntExtra("SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL", 1);

        TextView tvMissionScore = findViewById(R.id.tvMissionScore);
        TextView tvXpEarned = findViewById(R.id.tvXpEarned);
        Button btnDone = findViewById(R.id.btnDone);

        tvMissionScore.setText("Score: " + score + " / " + total + " Scenarios Cleared");

        long userId = sessionManager.getUserId();
        int xpReward = 100;

        List<Mission> missions = dbHelper.getAllMissions(userId);
        for (Mission m : missions) {
            if (m.getMissionId() == missionId) {
                xpReward = m.getXpReward();
                break;
            }
        }

        boolean newlyCompleted = dbHelper.markMissionCompleted(userId, missionId, score);
        if (newlyCompleted) {
            XPManager.awardXp(this, userId, xpReward);
            tvXpEarned.setText("+" + xpReward + " XP Earned!");
        } else {
            tvXpEarned.setText("Completed (Reward Claimed)");
        }

        btnDone.setOnClickListener(v -> finish());
    }
}
