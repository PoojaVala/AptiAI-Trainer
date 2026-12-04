package com.example.aptiai_project;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 pager;
    private TextView btnPrimary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        TextView skip = findViewById(R.id.txtSkip);
        pager = findViewById(R.id.pager);
        TabLayout dots = findViewById(R.id.dots);
        btnPrimary = findViewById(R.id.btnPrimary);

        List<OnboardingPage> pages = new ArrayList<>();
        pages.add(new OnboardingPage(
                R.drawable.illu_onboard_1,
                "Daily aptitude practice",
                "Short, focused drills across Quantitative, Logical, and Verbal topics."
        ));
        pages.add(new OnboardingPage(
                R.drawable.illu_onboard_2,
                "Timed quizzes + AI hints",
                "Practice with a timer and get step-by-step hints whenever you’re stuck."
        ));
        pages.add(new OnboardingPage(
                R.drawable.illu_onboard_3,
                "Mock interviews (UI)",
                "Train your answers with a voice-style interview interface and view feedback."
        ));

        pager.setAdapter(new OnboardingAdapter(pages));

        new TabLayoutMediator(dots, pager, (tab, position) -> tab.setText("•")).attach();

        btnPrimary.setOnClickListener(v -> {
            int pos = pager.getCurrentItem();
            if (pos < pages.size() - 1) {
                pager.setCurrentItem(pos + 1, true);
            } else {
                goToAuth();
            }
        });

        skip.setOnClickListener(v -> goToAuth());

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                btnPrimary.setText(position == pages.size() - 1 ? getString(R.string.get_started) : getString(R.string.continue_text));
            }
        });
    }

    private void goToAuth() {
        // Mark onboarding as completed
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        prefs.edit().putBoolean("is_first_launch", false).apply();

        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }
}

