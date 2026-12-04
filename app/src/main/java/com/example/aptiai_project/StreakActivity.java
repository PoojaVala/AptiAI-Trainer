package com.example.aptiai_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Set;
import java.util.HashSet;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class StreakActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_streak);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int currentStreak = prefs.getInt("current_streak", 0);
        int maxStreak = prefs.getInt("max_streak", 0);
        int totalDays = prefs.getInt("total_active_days", 0);
        Set<String> activeDates = prefs.getStringSet("active_dates_set", new HashSet<>());

        ((TextView) findViewById(R.id.tvStreakCount)).setText(currentStreak + " Days");
        ((TextView) findViewById(R.id.tvMaxStreak)).setText(maxStreak + " Days");
        ((TextView) findViewById(R.id.tvTotalDays)).setText(String.valueOf(totalDays));

        setupCalendar(activeDates);

        findViewById(R.id.btnShare).setOnClickListener(v -> {
            String shareBody = "I'm on a " + currentStreak + " day study streak on AptiAI! 🔥 Join me to ace your aptitude tests.";
            Intent sharingIntent = new Intent(Intent.ACTION_SEND);
            sharingIntent.setType("text/plain");
            sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
            startActivity(Intent.createChooser(sharingIntent, "Share your progress"));
        });
    }

    private void setupCalendar(Set<String> activeDates) {
        Calendar cal = Calendar.getInstance();
        // Set to Monday of current week
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        markDay(findViewById(R.id.dayMon), "M", activeDates.contains(sdf.format(cal.getTime())));
        cal.add(Calendar.DAY_OF_YEAR, 1);
        markDay(findViewById(R.id.dayTue), "T", activeDates.contains(sdf.format(cal.getTime())));
        cal.add(Calendar.DAY_OF_YEAR, 1);
        markDay(findViewById(R.id.dayWed), "W", activeDates.contains(sdf.format(cal.getTime())));
        cal.add(Calendar.DAY_OF_YEAR, 1);
        markDay(findViewById(R.id.dayThu), "T", activeDates.contains(sdf.format(cal.getTime())));
        cal.add(Calendar.DAY_OF_YEAR, 1);
        markDay(findViewById(R.id.dayFri), "F", activeDates.contains(sdf.format(cal.getTime())));
        cal.add(Calendar.DAY_OF_YEAR, 1);
        markDay(findViewById(R.id.daySat), "S", activeDates.contains(sdf.format(cal.getTime())));
        cal.add(Calendar.DAY_OF_YEAR, 1);
        markDay(findViewById(R.id.daySun), "S", activeDates.contains(sdf.format(cal.getTime())));
    }

    private void markDay(View dayView, String dayLabel, boolean isComplete) {
        TextView tv = dayView.findViewById(R.id.tvDayName);
        View dot = dayView.findViewById(R.id.viewDot);
        ImageView check = dayView.findViewById(R.id.imgCheck);

        tv.setText(dayLabel);
        if (isComplete) {
            dot.setVisibility(View.GONE);
            check.setVisibility(View.VISIBLE);
        } else {
            dot.setVisibility(View.VISIBLE);
            check.setVisibility(View.GONE);
        }
    }
}
