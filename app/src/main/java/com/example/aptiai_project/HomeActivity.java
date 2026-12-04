package com.example.aptiai_project;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new android.content.Intent(this, AuthActivity.class));
            finish();
            return;
        }

        String userName = getIntent().getStringExtra("user_name");
        
        // 1. Try getting name from Intent
        // 2. If empty, try getting it directly from Firebase Profile
        if (TextUtils.isEmpty(userName)) {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null && !TextUtils.isEmpty(user.getDisplayName())) {
                userName = user.getDisplayName();
            }
        }

        // 3. If still empty, use email prefix (e.g., 'john' from john@email.com)
        if (TextUtils.isEmpty(userName)) {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null && user.getEmail() != null) {
                String email = user.getEmail();
                userName = email.split("@")[0];
            }
        }

        // 4. Final fallback
        if (TextUtils.isEmpty(userName)) {
            userName = "User";
        }
        
        final String name = userName;

        TextView greeting = findViewById(R.id.txtGreeting);
        // Display "Hii " + Name
        greeting.setText("Hii " + name + " \uD83D\uDC4B");

        checkEarlyBirdAchievement();

        findViewById(R.id.avatarRing).setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(this, ProfileActivity.class);
            i.putExtra("user_name", name);
            startActivity(i);
        });

        findViewById(R.id.imgAvatar).setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(this, ProfileActivity.class);
            i.putExtra("user_name", name);
            startActivity(i);
        });

        findViewById(R.id.btnBell).setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(this, ProfileActivity.class);
            i.putExtra("user_name", name);
            startActivity(i);
        });

        RecyclerView rv = findViewById(R.id.rvFeatures);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(new FeatureAdapter(DummyData.homeFeatures()));

        findViewById(R.id.btnStartDaily).setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(this, QuizActivity.class);
            i.putExtra(PracticeCategoryActivity.EXTRA_CATEGORY_TITLE, "Daily Challenge");
            startActivity(i);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            }
            if (id == R.id.nav_practice) {
                startActivity(new android.content.Intent(this, PracticeCategoryActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_mock_test) {
                startActivity(new android.content.Intent(this, MockTestTopicSelectionActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_ai_response) {
                startActivity(new android.content.Intent(this, AiResponseActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_analytics) {
                startActivity(new android.content.Intent(this, AnalyticsActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void checkEarlyBirdAchievement() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int hour = cal.get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 8) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_EARLY_BIRD);
        }
    }
}
