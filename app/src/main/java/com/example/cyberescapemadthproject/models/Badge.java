package com.example.cyberescapemadthproject.models;

/**
 * Model class representing an Achievement Badge in CyberEscape.
 */
public class Badge {
    private long badgeId;
    private String badgeName;
    private String description;
    private String iconName;
    private int xpRequirement;
    private boolean isEarned;
    private String earnedAt;

    public Badge() {
    }

    public Badge(long badgeId, String badgeName, String description, String iconName, int xpRequirement) {
        this.badgeId = badgeId;
        this.badgeName = badgeName;
        this.description = description;
        this.iconName = iconName;
        this.xpRequirement = xpRequirement;
    }

    public long getBadgeId() {
        return badgeId;
    }

    public void setBadgeId(long badgeId) {
        this.badgeId = badgeId;
    }

    public String getBadgeName() {
        return badgeName;
    }

    public void setBadgeName(String badgeName) {
        this.badgeName = badgeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public int getXpRequirement() {
        return xpRequirement;
    }

    public void setXpRequirement(int xpRequirement) {
        this.xpRequirement = xpRequirement;
    }

    public boolean isEarned() {
        return isEarned;
    }

    public void setEarned(boolean earned) {
        isEarned = earned;
    }

    public String getEarnedAt() {
        return earnedAt;
    }

    public void setEarnedAt(String earnedAt) {
        this.earnedAt = earnedAt;
    }
}
