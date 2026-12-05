package com.example.cyberescapemadthproject.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.Lesson;
import com.example.cyberescapemadthproject.utils.SessionManager;
import com.example.cyberescapemadthproject.utils.XPManager;

import java.util.List;

/**
 * LessonDetailActivity displays full educational lesson content and handles XP completion rewards.
 */
public class LessonDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private long lessonId;
    private long userId;
    private Lesson currentLesson;

    private TextView tvDetailCategory, tvDetailTitle, tvDetailContent;
    private Button btnMarkCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson_detail);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        lessonId = getIntent().getLongExtra("LESSON_ID", 1);

        ImageView btnBack = findViewById(R.id.btnBack);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailContent = findViewById(R.id.tvDetailContent);
        btnMarkCompleted = findViewById(R.id.btnMarkCompleted);

        btnBack.setOnClickListener(v -> finish());

        loadLessonData();

        btnMarkCompleted.setOnClickListener(v -> markCompleted());
    }

    private void loadLessonData() {
        List<Lesson> lessons = dbHelper.getAllLessons(userId);
        for (Lesson lesson : lessons) {
            if (lesson.getLessonId() == lessonId) {
                currentLesson = lesson;
                break;
            }
        }

        if (currentLesson != null) {
            tvDetailCategory.setText(currentLesson.getCategory().toUpperCase());
            tvDetailTitle.setText(currentLesson.getTitle());
            tvDetailContent.setText(currentLesson.getContent());

            if (currentLesson.isCompleted()) {
                btnMarkCompleted.setText("Completed (Reward Claimed)");
                btnMarkCompleted.setEnabled(false);
                btnMarkCompleted.setAlpha(0.6f);
            }
        }
    }

    private void markCompleted() {
        if (currentLesson == null || userId <= 0) return;

        boolean newlyCompleted = dbHelper.markLessonCompleted(userId, lessonId);
        if (newlyCompleted) {
            XPManager.awardXp(this, userId, currentLesson.getXpReward());
            Toast.makeText(this, "Lesson Completed! +" + currentLesson.getXpReward() + " XP Earned!", Toast.LENGTH_LONG).show();

            btnMarkCompleted.setText("Completed (Reward Claimed)");
            btnMarkCompleted.setEnabled(false);
            btnMarkCompleted.setAlpha(0.6f);
        } else {
            Toast.makeText(this, "You have already claimed this lesson reward.", Toast.LENGTH_SHORT).show();
        }
    }
}
