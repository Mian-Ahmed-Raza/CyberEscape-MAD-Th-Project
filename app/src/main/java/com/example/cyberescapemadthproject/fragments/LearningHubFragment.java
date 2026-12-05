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
import com.example.cyberescapemadthproject.models.Lesson;
import com.example.cyberescapemadthproject.utils.SessionManager;

import java.util.List;

/**
 * LearningHubFragment presents the list of 6 cybersecurity educational lessons.
 */
public class LearningHubFragment extends Fragment {

    private RecyclerView rvLessons;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_learning_hub, container, false);

        if (getContext() != null) {
            dbHelper = DatabaseHelper.getInstance(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvLessons = view.findViewById(R.id.rvLessons);
        if (rvLessons != null) {
            rvLessons.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLessons();
    }

    public void loadLessons() {
        if (dbHelper == null || sessionManager == null) return;
        long userId = sessionManager.getUserId();
        List<Lesson> lessons = dbHelper.getAllLessons(userId);

        com.example.cyberescapemadthproject.adapters.LessonAdapter adapter =
                new com.example.cyberescapemadthproject.adapters.LessonAdapter(getContext(), lessons);
        if (rvLessons != null) {
            rvLessons.setAdapter(adapter);
        }
    }
}
