package com.example.aptiai_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtName, txtEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);

        setupOptions();
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }

    private void loadUserData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            String email = user.getEmail();
            txtName.setText(name == null || name.isEmpty() ? "User Name" : name);
            txtEmail.setText(email == null || email.isEmpty() ? "user@example.com" : email);
        }
    }

    private void setupOptions() {
        setupOption(R.id.optionAchievements, "Achievements", R.drawable.ic_logo, v -> {
            startActivity(new Intent(this, AchievementsActivity.class));
        });

        setupOption(R.id.optionStreak, "Study Streak", R.drawable.ic_timer, v -> {
            startActivity(new Intent(this, StreakActivity.class));
        });

        setupOption(R.id.optionBookmarks, "Bookmarks", R.drawable.ic_logo, v -> {
            startActivity(new Intent(this, BookmarksActivity.class));
        });

        setupOption(R.id.optionSettings, "Settings", R.drawable.ic_menu, v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });

        setupOption(R.id.optionSupport, "Help & Support", R.drawable.ic_mail, v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(android.net.Uri.parse("mailto:support@aptiai.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "App Support - AptiAI");
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });

        setupOption(R.id.optionLogout, "Logout", R.drawable.ic_lock, v -> {
            // 1. Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            // 2. Sign out from Google (to allow account switching)
            com.google.android.gms.auth.api.signin.GoogleSignInOptions gso = new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .build();
            com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this, gso).signOut().addOnCompleteListener(task -> {
                // 3. Navigate back to AuthActivity
                Intent intent = new Intent(this, AuthActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        });

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            intent.putExtra("user_name", getIntent().getStringExtra("user_name"));
            startActivity(intent);
        });

        findViewById(R.id.btnSettingsTop).setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });
    }

    private void setupOption(int id, String title, int iconRes, View.OnClickListener listener) {
        View view = findViewById(id);
        ((TextView) view.findViewById(R.id.title)).setText(title);
        ((android.widget.ImageView) view.findViewById(R.id.icon)).setImageResource(iconRes);
        view.setOnClickListener(listener);
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_practice) {
                startActivity(new Intent(this, PracticeCategoryActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_mock_test) {
                startActivity(new Intent(this, MockTestTopicSelectionActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_ai_response) {
                startActivity(new Intent(this, AiResponseActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_analytics) {
                startActivity(new Intent(this, AnalyticsActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
