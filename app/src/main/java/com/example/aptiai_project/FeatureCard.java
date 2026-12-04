package com.example.aptiai_project;

public class FeatureCard {
    public final String title;
    public final String subtitle;
    public final int iconRes;
    public final Class<?> targetActivity;

    public FeatureCard(String title, String subtitle, int iconRes, Class<?> targetActivity) {
        this.title = title;
        this.subtitle = subtitle;
        this.iconRes = iconRes;
        this.targetActivity = targetActivity;
    }
}

