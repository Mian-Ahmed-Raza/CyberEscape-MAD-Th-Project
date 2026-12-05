package com.example.cyberescapemadthproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.Badge;
import com.example.cyberescapemadthproject.utils.SessionManager;

import java.util.List;

/**
 * RewardsFragment displays earned and locked achievement badges.
 */
public class RewardsFragment extends Fragment {

    private RecyclerView rvBadges;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rewards, container, false);

        if (getContext() != null) {
            dbHelper = DatabaseHelper.getInstance(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvBadges = view.findViewById(R.id.rvBadges);
        if (rvBadges != null) {
            rvBadges.setLayoutManager(new GridLayoutManager(getContext(), 2));
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBadges();
    }

    public void loadBadges() {
        if (dbHelper == null || sessionManager == null) return;
        long userId = sessionManager.getUserId();
        List<Badge> badges = dbHelper.getAllBadgesWithUserStatus(userId);

        com.example.cyberescapemadthproject.adapters.BadgeAdapter adapter =
                new com.example.cyberescapemadthproject.adapters.BadgeAdapter(getContext(), badges);
        if (rvBadges != null) {
            rvBadges.setAdapter(adapter);
        }
    }
}
