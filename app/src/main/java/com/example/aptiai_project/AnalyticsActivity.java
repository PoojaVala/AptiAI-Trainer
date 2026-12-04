package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AnalyticsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_analytics);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_practice) {
                startActivity(new Intent(this, PracticeCategoryActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_mock_test) {
                startActivity(new Intent(this, MockTestTopicSelectionActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_ai_response) {
                startActivity(new Intent(this, AiResponseActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_analytics) {
                return true;
            }
            return false;
        });
    }
}
