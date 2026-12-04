package com.example.aptiai_project;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AchievementsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvAchievements);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        
        List<Achievement> list = new ArrayList<>();
        list.add(new Achievement("Early Bird", "Login before 8 AM", R.drawable.ic_timer, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_EARLY_BIRD)));
        list.add(new Achievement("Fast Learner", "Finish a quiz in < 5 mins", R.drawable.ic_logo, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_FAST_LEARNER)));
        list.add(new Achievement("Perfect Score", "Get 10/10 in a Mock Test", R.drawable.ic_check_circle, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_PERFECT_SCORE)));
        list.add(new Achievement("Logical Guru", "Score 100% in Logical section", R.drawable.ic_category_logic, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_LOGICAL_GURU)));
        list.add(new Achievement("Quant Master", "Score 100% in Quant section", R.drawable.ic_category_quant, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_QUANT_MASTER)));
        list.add(new Achievement("Verbal Ace", "Score 100% in Verbal section", R.drawable.ic_category_verbal, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_VERBAL_ACE)));
        list.add(new Achievement("Consistent", "Complete 5 days streak", R.drawable.ic_timer, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_CONSISTENT)));
        list.add(new Achievement("Interview Ready", "Complete 3 AI Interviews", R.drawable.ic_mic, 
                AchievementManager.isUnlocked(this, AchievementManager.KEY_INTERVIEW_READY)));

        rv.setAdapter(new AchievementAdapter(list));
    }
}
