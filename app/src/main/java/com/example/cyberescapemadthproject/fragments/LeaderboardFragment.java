package com.example.cyberescapemadthproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.User;
import com.example.cyberescapemadthproject.utils.SessionManager;

import java.util.List;

/**
 * LeaderboardFragment displays the SQLite local user ranking ordered by total_xp DESC.
 */
public class LeaderboardFragment extends Fragment {

    private RecyclerView rvLeaderboard;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_leaderboard, container, false);

        if (getContext() != null) {
            dbHelper = DatabaseHelper.getInstance(getContext());
        }

        rvLeaderboard = view.findViewById(R.id.rvLeaderboard);
        if (rvLeaderboard != null) {
            rvLeaderboard.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLeaderboard();
    }

    public void loadLeaderboard() {
        if (dbHelper == null) return;
        List<User> users = dbHelper.getLeaderboardUsers();

        long currentUserId = -1;
        if (getContext() != null) {
            currentUserId = new SessionManager(getContext()).getUserId();
        }

        com.example.cyberescapemadthproject.adapters.LeaderboardAdapter adapter =
                new com.example.cyberescapemadthproject.adapters.LeaderboardAdapter(getContext(), users, currentUserId);
        if (rvLeaderboard != null) {
            rvLeaderboard.setAdapter(adapter);
        }
    }
}
