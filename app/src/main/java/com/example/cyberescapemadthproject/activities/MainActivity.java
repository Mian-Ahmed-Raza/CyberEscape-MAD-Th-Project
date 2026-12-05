package com.example.cyberescapemadthproject.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.fragments.CyberChallengesFragment;
import com.example.cyberescapemadthproject.fragments.DashboardFragment;
import com.example.cyberescapemadthproject.fragments.LearningHubFragment;
import com.example.cyberescapemadthproject.fragments.MissionCenterFragment;
import com.example.cyberescapemadthproject.fragments.RewardsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * MainActivity serves as the main application shell containing BottomNavigationView.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNavigationView);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_dashboard) {
                selectedFragment = new DashboardFragment();
            } else if (itemId == R.id.nav_lessons) {
                selectedFragment = new LearningHubFragment();
            } else if (itemId == R.id.nav_missions) {
                selectedFragment = new MissionCenterFragment();
            } else if (itemId == R.id.nav_challenges) {
                selectedFragment = new CyberChallengesFragment();
            } else if (itemId == R.id.nav_rewards) {
                selectedFragment = new RewardsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Load default fragment on start
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new DashboardFragment())
                    .commit();
        }
    }

    public void navigateToTab(int menuItemId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }
}
