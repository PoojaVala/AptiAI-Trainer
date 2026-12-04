package com.example.aptiai_project;

public class Achievement {
    public final String title;
    public final String description;
    public final int iconRes;
    public final boolean isUnlocked;

    public Achievement(String title, String description, int iconRes, boolean isUnlocked) {
        this.title = title;
        this.description = description;
        this.iconRes = iconRes;
        this.isUnlocked = isUnlocked;
    }
}
