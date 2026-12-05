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
import com.example.cyberescapemadthproject.models.Mission;
import com.example.cyberescapemadthproject.utils.SessionManager;

import java.util.List;

/**
 * MissionCenterFragment displays the 5 virtual escape-room missions and their unlock status.
 */
public class MissionCenterFragment extends Fragment {

    private RecyclerView rvMissions;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mission_center, container, false);

        if (getContext() != null) {
            dbHelper = DatabaseHelper.getInstance(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvMissions = view.findViewById(R.id.rvMissions);
        if (rvMissions != null) {
            rvMissions.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMissions();
    }

    public void loadMissions() {
        if (dbHelper == null || sessionManager == null) return;
        long userId = sessionManager.getUserId();
        List<Mission> missions = dbHelper.getAllMissions(userId);

        com.example.cyberescapemadthproject.adapters.MissionAdapter adapter =
                new com.example.cyberescapemadthproject.adapters.MissionAdapter(getContext(), missions);
        if (rvMissions != null) {
            rvMissions.setAdapter(adapter);
        }
    }
}
