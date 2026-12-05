package com.example.cyberescapemadthproject.utils;

import android.content.Context;
import com.example.cyberescapemadthproject.database.DatabaseHelper;

/**
 * XPManager centralizes XP addition, level progression, and centralized badge unlocking.
 */
public class XPManager {

    public static int calculateLevel(int totalXp) {
        if (totalXp <= 0) {
            return 1;
        }
        return (totalXp / 100) + 1;
    }

    public static int getXpForNextLevel(int currentLevel) {
        return currentLevel * 100;
    }

    public static int getProgressInCurrentLevel(int totalXp) {
        return totalXp % 100;
    }

    /**
     * Awards XP to user, updates user level in SQLite, and triggers centralized badge check.
     */
    public static void awardXp(Context context, long userId, int xpAmount) {
        if (userId <= 0 || xpAmount <= 0) {
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        db.addXpToUser(userId, xpAmount);
        checkAndAwardBadges(context, userId);
    }

    /**
     * Centralized badge unlock evaluation for all badges (1 through 8).
     */
    public static void checkAndAwardBadges(Context context, long userId) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);

        int completedLessons = db.getCompletedLessonsCount(userId);
        int completedMissions = db.getCompletedMissionsCount(userId);

        // Badge 1: First Step (1 lesson completed)
        if (completedLessons >= 1) {
            db.awardBadgeToUser(userId, 1);
        }
        // Badge 2: First Mission (1 mission completed)
        if (completedMissions >= 1) {
            db.awardBadgeToUser(userId, 2);
        }
        // Badge 3: Phishing Expert (Mission 1 completed)
        if (db.isMissionCompletedByUser(userId, 1)) {
            db.awardBadgeToUser(userId, 3);
        }
        // Badge 4: Password Master (Mission 2 completed)
        if (db.isMissionCompletedByUser(userId, 2)) {
            db.awardBadgeToUser(userId, 4);
        }
        // Badge 5: Cyber Explorer (3 lessons completed)
        if (completedLessons >= 3) {
            db.awardBadgeToUser(userId, 5);
        }
        // Badge 6: Cyber Defender (All 5 missions completed)
        if (completedMissions >= 5) {
            db.awardBadgeToUser(userId, 6);
        }
        // Badge 7: Challenge Champion (Achieved 100% score in a challenge quiz)
        if (db.hasUserAchievedPerfectQuiz(userId)) {
            db.awardBadgeToUser(userId, 7);
        }
        // Badge 8: Knowledge Master (All 6 lessons completed)
        if (completedLessons >= 6) {
            db.awardBadgeToUser(userId, 8);
        }
    }
}
