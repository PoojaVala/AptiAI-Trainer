package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TopicSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice_category);

        String category = getIntent().getStringExtra("category_name");
        TextView title = findViewById(R.id.txtTitle);
        if (title != null) title.setText(category);

        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<String> topics = getTopicsForCategory(category);
        List<PracticeCategoryItem> items = new ArrayList<>();
        int questionCount = (category != null && category.contains("Quantitative")) ? 30 : 10;
        for (String t : topics) {
            items.add(new PracticeCategoryItem(t, questionCount, R.drawable.ic_check_circle));
        }

        PracticeCategoryAdapter adapter = new PracticeCategoryAdapter(items, item -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra(PracticeCategoryActivity.EXTRA_CATEGORY_TITLE, item.title);
            startActivity(i);
        });
        adapter.setShowCount(false);
        rv.setAdapter(adapter);
    }

    private List<String> getTopicsForCategory(String category) {
        if (category.contains("Logical")) {
            return Arrays.asList(
                    "Number Series", "Letter Series", "Analogy", "Classification",
                    "Coding-Decoding", "Blood Relations", "Direction Sense",
                    "Seating Arrangement", "Syllogism", "Venn Diagrams",
                    "Dice & Cubes", "Clock & Calendar"
            );
        } else if (category.contains("Quantitative")) {
            return Arrays.asList(
                    "Number System", "HCF & LCM", "Profit & Loss", "Simple Interest",
                    "Time & Work", "Time & Distance", "Percentages", "Ratio & Proportion",
                    "Averages", "Ages", "Permutation & Combination", "Probability"
            );
        } else {
            return Arrays.asList("Reading Comprehension", "Synonyms", "Antonyms", "Idioms", "Fill in blanks");
        }
    }
}
