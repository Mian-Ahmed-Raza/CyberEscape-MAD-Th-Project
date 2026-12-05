package com.example.cyberescapemadthproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.Mission;
import com.example.cyberescapemadthproject.utils.SessionManager;

import java.util.List;

/**
 * MissionInstructionsActivity provides story overview and rules before starting an escape room mission.
 */
public class MissionInstructionsActivity extends AppCompatActivity {

    private long missionId;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Mission currentMission;

    private TextView tvMissionTitle, tvMissionDifficulty, tvMissionDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_instructions);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        missionId = getIntent().getLongExtra("MISSION_ID", 1);

        ImageView btnBack = findViewById(R.id.btnBack);
        tvMissionTitle = findViewById(R.id.tvMissionTitle);
        tvMissionDifficulty = findViewById(R.id.tvMissionDifficulty);
        tvMissionDescription = findViewById(R.id.tvMissionDescription);
        Button btnStartMission = findViewById(R.id.btnStartMission);

        btnBack.setOnClickListener(v -> finish());

        loadMissionData();

        btnStartMission.setOnClickListener(v -> {
            Intent intent = new Intent(MissionInstructionsActivity.this, MissionGameplayActivity.class);
            intent.putExtra("MISSION_ID", missionId);
            startActivity(intent);
            finish();
        });
    }

    private void loadMissionData() {
        long userId = sessionManager.getUserId();
        List<Mission> list = dbHelper.getAllMissions(userId);
        for (Mission m : list) {
            if (m.getMissionId() == missionId) {
                currentMission = m;
                break;
            }
        }

        if (currentMission != null) {
            tvMissionTitle.setText(currentMission.getTitle());
            tvMissionDifficulty.setText("DIFFICULTY: " + currentMission.getDifficulty().toUpperCase());
            tvMissionDescription.setText(currentMission.getDescription());
        }
    }
}
