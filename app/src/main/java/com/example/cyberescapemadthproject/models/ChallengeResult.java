package com.example.cyberescapemadthproject.models;

/**
 * Model class representing the result of a quiz attempt by a User.
 */
public class ChallengeResult {
    private long resultId;
    private long userId;
    private int score;
    private int totalQuestions;
    private int xpEarned;
    private String completedAt;

    public ChallengeResult() {
    }

    public ChallengeResult(long resultId, long userId, int score, int totalQuestions, int xpEarned, String completedAt) {
        this.resultId = resultId;
        this.userId = userId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.xpEarned = xpEarned;
        this.completedAt = completedAt;
    }

    public long getResultId() {
        return resultId;
    }

    public void setResultId(long resultId) {
        this.resultId = resultId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getXpEarned() {
        return xpEarned;
    }

    public void setXpEarned(int xpEarned) {
        this.xpEarned = xpEarned;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(String completedAt) {
        this.completedAt = completedAt;
    }
}
