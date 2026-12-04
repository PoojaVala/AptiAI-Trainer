package com.example.aptiai_project;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AchievementManager {
    private static final String PREF_NAME = "achievements_prefs";
    
    public static final String KEY_EARLY_BIRD = "early_bird";
    public static final String KEY_FAST_LEARNER = "fast_learner";
    public static final String KEY_PERFECT_SCORE = "perfect_score";
    public static final String KEY_LOGICAL_GURU = "logical_guru";
    public static final String KEY_QUANT_MASTER = "quant_master";
    public static final String KEY_VERBAL_ACE = "verbal_ace";
    public static final String KEY_CONSISTENT = "consistent";
    public static final String KEY_INTERVIEW_READY = "interview_ready";

    public static void unlockAchievement(Context context, String key) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(key, false)) {
            prefs.edit().putBoolean(key, true).apply();
            
            // Sync to Firebase
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid != null) {
                FirebaseDatabase.getInstance().getReference("users")
                        .child(uid).child("achievements").child(key).setValue(true);
            }

            String name = key.replace("_", " ");
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            android.widget.Toast.makeText(context, "🏆 Achievement Unlocked: " + name, android.widget.Toast.LENGTH_LONG).show();
        }
    }

    public static boolean isUnlocked(Context context, String key) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getBoolean(key, false);
    }
    
    public static void incrementInterviewCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int count = prefs.getInt("interview_count", 0) + 1;
        prefs.edit().putInt("interview_count", count).apply();
        
        // Sync count to Firebase
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference("users")
                    .child(uid).child("stats").child("interview_count").setValue(count);
        }

        if (count >= 3) {
            unlockAchievement(context, KEY_INTERVIEW_READY);
        }
    }

    public static void updateStreak(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        long lastTime = prefs.getLong("last_activity_date", 0);
        int currentStreak = prefs.getInt("current_streak", 0);
        int totalDays = prefs.getInt("total_active_days", 0);
        int maxStreak = prefs.getInt("max_streak", 0);

        long now = System.currentTimeMillis();
        java.util.Calendar calNow = java.util.Calendar.getInstance();
        java.util.Calendar calLast = java.util.Calendar.getInstance();
        calLast.setTimeInMillis(lastTime);

        boolean isSameDay = calNow.get(java.util.Calendar.YEAR) == calLast.get(java.util.Calendar.YEAR) &&
                           calNow.get(java.util.Calendar.DAY_OF_YEAR) == calLast.get(java.util.Calendar.DAY_OF_YEAR);

        if (isSameDay) return;

        calLast.add(java.util.Calendar.DAY_OF_YEAR, 1);
        boolean isNextDay = calNow.get(java.util.Calendar.YEAR) == calLast.get(java.util.Calendar.YEAR) &&
                           calNow.get(java.util.Calendar.DAY_OF_YEAR) == calLast.get(java.util.Calendar.DAY_OF_YEAR);

        if (isNextDay) {
            currentStreak++;
        } else {
            currentStreak = 1;
        }

        if (currentStreak >= 5) {
            unlockAchievement(context, KEY_CONSISTENT);
        }

        if (currentStreak > maxStreak) maxStreak = currentStreak;
        totalDays++;

        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
        java.util.Set<String> activeDates = prefs.getStringSet("active_dates_set", new java.util.HashSet<>());
        java.util.Set<String> newDates = new java.util.HashSet<>(activeDates);
        newDates.add(today);

        prefs.edit()
                .putLong("last_activity_date", now)
                .putInt("current_streak", currentStreak)
                .putInt("total_active_days", totalDays)
                .putInt("max_streak", maxStreak)
                .putStringSet("active_dates_set", newDates)
                .apply();

        // Sync stats to Firebase
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            DatabaseReference statsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("stats");
            Map<String, Object> updates = new HashMap<>();
            updates.put("current_streak", currentStreak);
            updates.put("max_streak", maxStreak);
            updates.put("total_days", totalDays);
            statsRef.updateChildren(updates);
        }
    }
}
