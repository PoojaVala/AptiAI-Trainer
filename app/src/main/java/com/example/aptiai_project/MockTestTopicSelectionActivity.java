package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockTestTopicSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice_category); // Reusing layout

        TextView title = findViewById(R.id.txtTitle);
        if (title != null) title.setText("Select Topic for Mock Test");

        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Combine all topics for a comprehensive list or let them pick category first
        // For simplicity and better UX, let's show Categories first
        List<PracticeCategoryItem> categories = Arrays.asList(
                new PracticeCategoryItem("Full Mock Test", 50, R.drawable.ic_logo),
                new PracticeCategoryItem("Quantitative Mock", 20, R.drawable.ic_category_quant),
                new PracticeCategoryItem("Logical Mock", 20, R.drawable.ic_category_logic),
                new PracticeCategoryItem("Verbal Mock", 20, R.drawable.ic_category_verbal)
        );

        PracticeCategoryAdapter adapter = new PracticeCategoryAdapter(categories, item -> {
            // Start QuizActivity in "Mock Mode"
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(PracticeCategoryActivity.EXTRA_CATEGORY_TITLE, item.title);
            i.putExtra("is_mock", true); // Pass a flag for mock test behavior
            startActivity(i);
        });
        adapter.setShowCount(false);
        rv.setAdapter(adapter);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_mock_test);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_mock_test) return true;
            if (id == R.id.nav_practice) {
                startActivity(new Intent(this, PracticeCategoryActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_ai_response) {
                startActivity(new Intent(this, AiResponseActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_analytics) {
                startActivity(new Intent(this, AnalyticsActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
