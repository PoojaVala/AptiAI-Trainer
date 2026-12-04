package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Arrays;
import java.util.List;

public class PracticeCategoryActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_TITLE = "category_title";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice_category);

        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Reverting to the 3 main topics only
        List<PracticeCategoryItem> categories = Arrays.asList(
                new PracticeCategoryItem("Quantitative Aptitude", 30, R.drawable.ic_category_quant),
                new PracticeCategoryItem("Logical Reasoning", 10, R.drawable.ic_category_logic),
                new PracticeCategoryItem("Verbal Ability", 9, R.drawable.ic_category_verbal)
        );

        rv.setAdapter(new PracticeCategoryAdapter(categories, item -> {
            Intent i = new Intent(PracticeCategoryActivity.this, TopicSelectionActivity.class);
            i.putExtra("category_name", item.title);
            startActivity(i);
        }));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_practice);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_practice) return true;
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
                startActivity(new Intent(this, AnalyticsActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
