package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MockTestResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mock_test_result);
        setupBottomNav();

        // Get data from Intent
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 10);
        int correct = getIntent().getIntExtra("correct", 0);
        int incorrect = getIntent().getIntExtra("incorrect", 0);
        int unattempted = getIntent().getIntExtra("unattempted", 0);

        int quantCorrect = getIntent().getIntExtra("quantCorrect", 0);
        int quantTotal = getIntent().getIntExtra("quantTotal", 0);
        int logicalCorrect = getIntent().getIntExtra("logicalCorrect", 0);
        int logicalTotal = getIntent().getIntExtra("logicalTotal", 0);
        int verbalCorrect = getIntent().getIntExtra("verbalCorrect", 0);
        int verbalTotal = getIntent().getIntExtra("verbalTotal", 0);

        // UI References
        TextView tvTotalScore = findViewById(R.id.tvTotalScore);
        TextView tvFeedback = findViewById(R.id.tvFeedback);
        TextView tvCorrect = findViewById(R.id.tvCorrect);
        TextView tvIncorrect = findViewById(R.id.tvIncorrect);
        TextView tvUnattempted = findViewById(R.id.tvUnattempted);
        
        TextView tvQuantScore = findViewById(R.id.tvQuantScore);
        android.widget.ProgressBar pbQuant = findViewById(R.id.pbQuant);
        TextView tvLogicalScore = findViewById(R.id.tvLogicalScore);
        android.widget.ProgressBar pbLogical = findViewById(R.id.pbLogical);
        TextView tvVerbalScore = findViewById(R.id.tvVerbalScore);
        android.widget.ProgressBar pbVerbal = findViewById(R.id.pbVerbal);

        Button btnViewSolutions = findViewById(R.id.btnViewSolutions);
        ImageButton btnBack = findViewById(R.id.btnBack);

        // Set Data
        tvTotalScore.setText(String.valueOf(score));
        tvCorrect.setText(String.valueOf(correct));
        tvIncorrect.setText(String.valueOf(incorrect));
        tvUnattempted.setText(String.valueOf(unattempted));

        // Sectional Analysis
        tvQuantScore.setText(String.format(java.util.Locale.getDefault(), "%d/%d", quantCorrect, quantTotal));
        pbQuant.setProgress(quantTotal > 0 ? (quantCorrect * 100 / quantTotal) : 0);
        
        tvLogicalScore.setText(String.format(java.util.Locale.getDefault(), "%d/%d", logicalCorrect, logicalTotal));
        pbLogical.setProgress(logicalTotal > 0 ? (logicalCorrect * 100 / logicalTotal) : 0);

        tvVerbalScore.setText(String.format(java.util.Locale.getDefault(), "%d/%d", verbalCorrect, verbalTotal));
        pbVerbal.setProgress(verbalTotal > 0 ? (verbalCorrect * 100 / verbalTotal) : 0);

        if (score >= (total * 0.7)) {
            tvFeedback.setText("Excellent! 🏆");
        } else if (score >= (total * 0.4)) {
            tvFeedback.setText("Good Job! 👏");
        } else {
            tvFeedback.setText("Keep Practicing! 💪");
        }

        btnBack.setOnClickListener(v -> finish());
        btnViewSolutions.setOnClickListener(v -> {
            // Future: Show solutions
            finish();
        });
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_mock_test);
        bottomNav.setOnItemSelectedListener(item -> {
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
