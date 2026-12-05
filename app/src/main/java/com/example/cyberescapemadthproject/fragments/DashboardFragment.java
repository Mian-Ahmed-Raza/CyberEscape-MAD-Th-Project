package com.example.cyberescapemadthproject.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.activities.DailyChallengeActivity;
import com.example.cyberescapemadthproject.activities.MainActivity;
import com.example.cyberescapemadthproject.activities.MissionInstructionsActivity;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.DailyChallenge;
import com.example.cyberescapemadthproject.models.User;
import com.example.cyberescapemadthproject.utils.SessionManager;
import com.example.cyberescapemadthproject.utils.XPManager;

/**
 * DashboardFragment serves as the Home screen of CyberEscape, presenting user metrics and quick shortcuts.
 */
public class DashboardFragment extends Fragment {

    private TextView tvWelcomeUser, tvUserStreak, tvLevelTitle, tvTotalXp, tvXpProgressText, tvDailyDesc;
    private ProgressBar pbXpProgress;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        if (getContext() != null) {
            dbHelper = DatabaseHelper.getInstance(getContext());
            sessionManager = new SessionManager(getContext());
        }

        tvWelcomeUser = view.findViewById(R.id.tvWelcomeUser);
        tvUserStreak = view.findViewById(R.id.tvUserStreak);
        tvLevelTitle = view.findViewById(R.id.tvLevelTitle);
        tvTotalXp = view.findViewById(R.id.tvTotalXp);
        tvXpProgressText = view.findViewById(R.id.tvXpProgressText);
        tvDailyDesc = view.findViewById(R.id.tvDailyDesc);
        pbXpProgress = view.findViewById(R.id.pbXpProgress);

        Button btnStartDaily = view.findViewById(R.id.btnStartDaily);
        Button btnContinueMission = view.findViewById(R.id.btnContinueMission);
        CardView cardNavLearn = view.findViewById(R.id.cardNavLearn);
        CardView cardNavChallenges = view.findViewById(R.id.cardNavChallenges);

        btnStartDaily.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), DailyChallengeActivity.class);
            startActivity(intent);
        });

        btnContinueMission.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MissionInstructionsActivity.class);
            intent.putExtra("MISSION_ID", 1L);
            startActivity(intent);
        });

        cardNavLearn.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_lessons);
            }
        });

        cardNavChallenges.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_challenges);
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        if (sessionManager == null || dbHelper == null) return;

        long userId = sessionManager.getUserId();
        User user = dbHelper.getUserById(userId);

        if (user != null) {
            tvWelcomeUser.setText("Welcome back, " + user.getFullName() + "!");
            tvUserStreak.setText("🔥 " + user.getStreakCount() + " Day Active Streak");

            int level = user.getCurrentLevel();
            int xp = user.getTotalXp();
            int progress = XPManager.getProgressInCurrentLevel(xp);

            tvLevelTitle.setText("Level " + level + " Security Recruit");
            tvTotalXp.setText(xp + " XP");
            pbXpProgress.setProgress(progress);
            tvXpProgressText.setText(progress + " / 100 XP to Level " + (level + 1));
        }

        DailyChallenge daily = dbHelper.getTodayDailyChallenge(userId);
        if (daily != null) {
            if (daily.isCompleted()) {
                tvDailyDesc.setText("Daily challenge completed! Check back tomorrow.");
            } else {
                tvDailyDesc.setText(daily.getTitle() + " (+75 XP)");
            }
        }
    }
}
