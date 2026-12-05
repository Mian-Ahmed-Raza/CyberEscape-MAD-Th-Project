package com.example.cyberescapemadthproject.models;

/**
 * Model class representing an educational lesson in CyberEscape.
 */
public class Lesson {
    private long lessonId;
    private String title;
    private String category;
    private String description;
    private String content;
    private int xpReward;
    private boolean isCompleted;

    public Lesson() {
    }

    public Lesson(long lessonId, String title, String category, String description, String content, int xpReward) {
        this.lessonId = lessonId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.content = content;
        this.xpReward = xpReward;
    }

    public long getLessonId() {
        return lessonId;
    }

    public void setLessonId(long lessonId) {
        this.lessonId = lessonId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getXpReward() {
        return xpReward;
    }

    public void setXpReward(int xpReward) {
        this.xpReward = xpReward;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
