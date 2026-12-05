package com.example.cyberescapemadthproject.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.activities.LessonDetailActivity;
import com.example.cyberescapemadthproject.models.Lesson;

import java.util.List;

/**
 * Adapter class for displaying lessons in RecyclerView.
 */
public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    private final Context context;
    private final List<Lesson> lessonList;

    public LessonAdapter(Context context, List<Lesson> lessonList) {
        this.context = context;
        this.lessonList = lessonList;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        Lesson lesson = lessonList.get(position);

        holder.tvLessonCategory.setText(lesson.getCategory().toUpperCase());
        holder.tvLessonTitle.setText(lesson.getTitle());
        holder.tvLessonDescription.setText(lesson.getDescription());
        holder.tvLessonReward.setText("+" + lesson.getXpReward() + " XP");

        if (lesson.isCompleted()) {
            holder.tvLessonStatus.setText("✓ COMPLETED");
            holder.tvLessonStatus.setTextColor(Color.parseColor("#22C55E"));
        } else {
            holder.tvLessonStatus.setText("PENDING");
            holder.tvLessonStatus.setTextColor(Color.parseColor("#64748B"));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, LessonDetailActivity.class);
            intent.putExtra("LESSON_ID", lesson.getLessonId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return lessonList != null ? lessonList.size() : 0;
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        TextView tvLessonCategory, tvLessonTitle, tvLessonDescription, tvLessonStatus, tvLessonReward;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLessonCategory = itemView.findViewById(R.id.tvLessonCategory);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
            tvLessonDescription = itemView.findViewById(R.id.tvLessonDescription);
            tvLessonStatus = itemView.findViewById(R.id.tvLessonStatus);
            tvLessonReward = itemView.findViewById(R.id.tvLessonReward);
        }
    }
}
