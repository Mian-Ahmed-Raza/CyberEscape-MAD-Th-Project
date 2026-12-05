package com.example.cyberescapemadthproject.models;

/**
 * Model class representing a Virtual Escape-Room Mission.
 */
public class Mission {
    private long missionId;
    private String title;
    private String description;
    private String difficulty;
    private int xpReward;
    private long requiredPreviousMission;
    private boolean isUnlocked;
    private boolean isCompleted;

    public Mission() {
    }

    public Mission(long missionId, String title, String description, String difficulty, int xpReward, long requiredPreviousMission) {
        this.missionId = missionId;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.xpReward = xpReward;
        this.requiredPreviousMission = requiredPreviousMission;
    }

    public long getMissionId() {
        return missionId;
    }

    public void setMissionId(long missionId) {
        this.missionId = missionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getXpReward() {
        return xpReward;
    }

    public void setXpReward(int xpReward) {
        this.xpReward = xpReward;
    }

    public long getRequiredPreviousMission() {
        return requiredPreviousMission;
    }

    public void setRequiredPreviousMission(long requiredPreviousMission) {
        this.requiredPreviousMission = requiredPreviousMission;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    public void setUnlocked(boolean unlocked) {
        isUnlocked = unlocked;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
