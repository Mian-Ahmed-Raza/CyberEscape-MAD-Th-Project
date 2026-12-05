package com.example.cyberescapemadthproject.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.activities.QuizGameplayActivity;

/**
 * CyberChallengesFragment presents quiz mode options (Multiple Choice, True/False).
 */
public class CyberChallengesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cyber_challenges, container, false);

        Button btnStartMcq = view.findViewById(R.id.btnStartMcq);
        Button btnStartTrueFalse = view.findViewById(R.id.btnStartTrueFalse);

        btnStartMcq.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), QuizGameplayActivity.class);
            intent.putExtra("QUIZ_MODE", "MCQ");
            startActivity(intent);
        });

        btnStartTrueFalse.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), QuizGameplayActivity.class);
            intent.putExtra("QUIZ_MODE", "TRUE_FALSE");
            startActivity(intent);
        });

        return view;
    }
}
