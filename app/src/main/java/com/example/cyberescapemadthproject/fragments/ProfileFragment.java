package com.example.cyberescapemadthproject.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.activities.LoginActivity;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.User;
import com.example.cyberescapemadthproject.utils.SessionManager;

/**
 * ProfileFragment displays user account information, statistics, and logout functionality.
 */
public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileUsername, tvProfileEmail;
    private TextView tvStatLevelXp, tvStatLessons, tvStatMissions, tvStatStreak;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getContext() != null) {
            dbHelper = DatabaseHelper.getInstance(getContext());
            sessionManager = new SessionManager(getContext());
        }

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileUsername = view.findViewById(R.id.tvProfileUsername);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);

        tvStatLevelXp = view.findViewById(R.id.tvStatLevelXp);
        tvStatLessons = view.findViewById(R.id.tvStatLessons);
        tvStatMissions = view.findViewById(R.id.tvStatMissions);
        tvStatStreak = view.findViewById(R.id.tvStatStreak);

        Button btnLogout = view.findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            if (sessionManager != null) {
                sessionManager.logoutUser();
            }
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void loadProfileData() {
        if (sessionManager == null || dbHelper == null) return;

        long userId = sessionManager.getUserId();
        User user = dbHelper.getUserById(userId);

        if (user != null) {
            tvProfileName.setText(user.getFullName());
            tvProfileUsername.setText("@" + user.getUsername());
            tvProfileEmail.setText(user.getEmail());

            tvStatLevelXp.setText("Level " + user.getCurrentLevel() + " Recruit | " + user.getTotalXp() + " Total XP");
            tvStatLessons.setText("Lessons Completed: " + dbHelper.getCompletedLessonsCount(userId) + " / 6");
            tvStatMissions.setText("Escape Room Missions Cleared: " + dbHelper.getCompletedMissionsCount(userId) + " / 5");
            tvStatStreak.setText("Active Streak: " + user.getStreakCount() + " Days");
        }
    }
}
