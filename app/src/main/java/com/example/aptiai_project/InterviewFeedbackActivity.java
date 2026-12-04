package com.example.aptiai_project;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class InterviewFeedbackActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interview_feedback);

        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvWpm = findViewById(R.id.tvWpm);
        TextView tvFillers = findViewById(R.id.tvFillers);
        TextView tvRole = findViewById(R.id.tvRole);
        TextView tvFeedback = findViewById(R.id.tvFeedback);
        Button btnHome = findViewById(R.id.btnHome);

        int score = getIntent().getIntExtra("score", 0);
        int avgWpm = getIntent().getIntExtra("avg_wpm", 0);
        int fillerCount = getIntent().getIntExtra("filler_count", 0);
        String role = getIntent().getStringExtra("interview_type");
        String aiSummary = getIntent().getStringExtra("ai_summary");

        tvScore.setText(String.format(Locale.getDefault(), "%d/100", score));
        tvWpm.setText(String.valueOf(avgWpm));
        tvFillers.setText(String.valueOf(fillerCount));
        tvRole.setText(role);
        
        if (aiSummary != null && !aiSummary.isEmpty()) {
            tvFeedback.setText(aiSummary);
        }

        btnHome.setOnClickListener(v -> finish());
    }
}
