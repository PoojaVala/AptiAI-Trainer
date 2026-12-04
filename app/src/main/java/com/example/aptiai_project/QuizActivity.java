package com.example.aptiai_project;

import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aptiai_project.network.OnlineQuestionMapper;
import com.example.aptiai_project.network.RetrofitClient;
import com.example.aptiai_project.network.TriviaModels;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizActivity extends AppCompatActivity {

    private static final long QUESTION_TIME_MS = 30_000L;

    private TextView txtCategory;
    private TextView txtTimer;
    private TextView txtProgress;
    private TextView txtQuestion;
    private RadioGroup rgOptions;
    private RadioButton rb1, rb2, rb3, rb4;
    private TextView btnNext, btnHint, btnExplanation;
    private View btnBookmark;
    private ProgressBar progressLoading;

    private List<Question> questions;
    private int index = 0;
    private int score = 0;
    private int incorrectCount = 0;
    private int quantCorrect = 0, quantTotal = 0;
    private int logicalCorrect = 0, logicalTotal = 0;
    private int verbalCorrect = 0, verbalTotal = 0;
    private CountDownTimer timer;
    private boolean isMock = false;
    private long quizStartTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        isMock = getIntent().getBooleanExtra("is_mock", false);
        String category = getIntent().getStringExtra(PracticeCategoryActivity.EXTRA_CATEGORY_TITLE);
        if (TextUtils.isEmpty(category)) category = "Practice";

        txtCategory = findViewById(R.id.txtCategory);
        txtTimer = findViewById(R.id.txtTimer);
        txtProgress = findViewById(R.id.txtProgress);
        txtQuestion = findViewById(R.id.txtQuestion);
        rgOptions = findViewById(R.id.rgOptions);
        rb1 = findViewById(R.id.rb1);
        rb2 = findViewById(R.id.rb2);
        rb3 = findViewById(R.id.rb3);
        rb4 = findViewById(R.id.rb4);
        btnNext = findViewById(R.id.btnNext);
        btnHint = findViewById(R.id.btnHint);
        btnExplanation = findViewById(R.id.btnExplanation);
        btnBookmark = findViewById(R.id.btnBookmark);
        progressLoading = findViewById(R.id.progressLoading);

        txtCategory.setText(category);

        // Determine question limit: 30 for Quant practice, 50 for Mock, 15 otherwise
        int limit = 15;
        if (isMock) {
            limit = 50;
        } else if (isQuantitativeTopic(category)) {
            limit = 30;
        }

        loadQuestionsFromMyApi(category, limit);
        quizStartTime = System.currentTimeMillis();

        btnNext.setOnClickListener(v -> onNextClicked());
        btnHint.setOnClickListener(v -> showAiHint());
        btnExplanation.setOnClickListener(v -> showExplanation());
        btnBookmark.setOnClickListener(v -> bookmarkCurrentQuestion());
    }

    private void bookmarkCurrentQuestion() {
        if (questions == null || index >= questions.size()) return;
        
        Question q = questions.get(index);
        Bookmark bookmark = new Bookmark(
                String.valueOf(System.currentTimeMillis()),
                q.section != null ? q.section : txtCategory.getText().toString(),
                q.prompt,
                q.explanation != null ? q.explanation : "No explanation available."
        );

        saveBookmark(bookmark);
        Toast.makeText(this, "Question Bookmarked! ⭐", Toast.LENGTH_SHORT).show();
    }

    private void saveBookmark(Bookmark bookmark) {
        android.content.SharedPreferences prefs = getSharedPreferences("bookmarks_prefs", MODE_PRIVATE);
        String json = prefs.getString("bookmarks_list", "[]");
        com.google.gson.Gson gson = new com.google.gson.Gson();
        java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<List<Bookmark>>(){}.getType();
        List<Bookmark> list = gson.fromJson(json, type);
        
        list.add(bookmark);
        
        prefs.edit().putString("bookmarks_list", gson.toJson(list)).apply();
    }

    private void showExplanation() {
        if (questions == null || index >= questions.size()) return;

        Question q = questions.get(index);
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Explanation");
        builder.setMessage(q.explanation != null ? q.explanation : "No explanation available.");
        builder.setPositiveButton("Got it", null);
        builder.show();
    }

    private void showAiHint() {
        if (questions == null || index >= questions.size()) return;
        
        Question q = questions.get(index);
        StringBuilder hint = new StringBuilder();
        hint.append("💡 AI Hint:\n");
        if (q.hintSteps != null && !q.hintSteps.isEmpty()) {
            // Use the first part of hintSteps as a hint
            hint.append(q.hintSteps.get(0));
        } else {
            hint.append("Try to analyze the pattern or use the elimination method.");
        }

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(" AI Assistant");
        builder.setMessage(hint.toString());
        builder.setPositiveButton("Got it", null);
        builder.show();
    }

    private boolean isQuantitativeTopic(String topic) {
        if (topic == null) return false;
        if (topic.contains("Quantitative")) return true;
        List<String> quantTopics = Arrays.asList(
                "Number System", "HCF & LCM", "Profit & Loss", "Simple Interest",
                "Time & Work", "Time & Distance", "Percentages", "Ratio & Proportion",
                "Averages", "Ages", "Permutation & Combination", "Probability"
        );
        return quantTopics.contains(topic);
    }

    private void loadQuestionsFromMyApi(String topic, int limit) {
        progressLoading.setVisibility(View.VISIBLE);
        setUiEnabled(false);
        txtQuestion.setText("Connecting to AptiAI Server...");

        // Replace with your actual computer IP!
        String myServerIp = "http://[2401:4900:1a84:7a7:1f07:3fd:19e1:f93]:3000/";

        RetrofitClient.customApi(myServerIp).getQuestions(topic).enqueue(new Callback<List<Question>>() {
            @Override
            public void onResponse(Call<List<Question>> call, Response<List<Question>> response) {
                progressLoading.setVisibility(View.GONE);
                setUiEnabled(true);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    questions = response.body();
                    if (questions.size() > limit) {
                        questions = new java.util.ArrayList<>(questions.subList(0, limit));
                    }
                    resetScores();
                    showQuestion();
                } else {
                    loadTopicQuestions(topic, limit); // Fallback
                }
            }

            @Override
            public void onFailure(Call<List<Question>> call, Throwable t) {
                progressLoading.setVisibility(View.GONE);
                setUiEnabled(true);
                loadTopicQuestions(topic, limit); // Fallback if server is off
            }
        });
    }

    private void loadTopicQuestions(String topic, int limit) {
        progressLoading.setVisibility(View.GONE);
        questions = DummyData.sampleQuestions(topic);
        
        if (questions == null || questions.isEmpty()) {
            txtQuestion.setText("No questions available for this topic yet.");
            setUiEnabled(false);
        } else {
            if (questions.size() > limit) {
                questions = new java.util.ArrayList<>(questions.subList(0, limit));
            }
            resetScores();
            showQuestion();
        }
    }

    private void loadOnlineQuestions() {
        progressLoading.setVisibility(View.VISIBLE);
        setUiEnabled(false);
        txtQuestion.setText("Fetching questions from AI server...");

        final int count;
        if (isMock) {
            count = 50;
        } else if (isQuantitativeTopic(txtCategory.getText().toString())) {
            count = 30;
        } else {
            count = 15;
        }

        RetrofitClient.triviaApi().getQuestions(count, "multiple").enqueue(new Callback<TriviaModels.TriviaResponse>() {
            @Override
            public void onResponse(Call<TriviaModels.TriviaResponse> call, Response<TriviaModels.TriviaResponse> response) {
                progressLoading.setVisibility(View.GONE);
                setUiEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    questions = OnlineQuestionMapper.toQuestions(response.body().results);
                    if (questions.isEmpty()) {
                        txtQuestion.setText("No online questions found.");
                    } else {
                        resetScores();
                        showQuestion();
                    }
                } else {
                    Toast.makeText(QuizActivity.this, "Failed to load online questions. Loading local instead.", Toast.LENGTH_SHORT).show();
                    loadTopicQuestions("Practice", count);
                }
            }

            @Override
            public void onFailure(Call<TriviaModels.TriviaResponse> call, Throwable t) {
                progressLoading.setVisibility(View.GONE);
                setUiEnabled(true);
                Toast.makeText(QuizActivity.this, "Network error. Loading local instead.", Toast.LENGTH_SHORT).show();
                loadTopicQuestions("Practice", count);
            }
        });
    }

    private void showQuestion() {
        if (index >= questions.size()) {
            finishQuiz();
            return;
        }

        Question q = questions.get(index);
        txtProgress.setText((index + 1) + "/" + questions.size());
        txtQuestion.setText(q.prompt);

        rb1.setText(q.options.size() > 0 ? q.options.get(0) : "");
        rb2.setText(q.options.size() > 1 ? q.options.get(1) : "");
        rb3.setText(q.options.size() > 2 ? q.options.get(2) : "");
        rb4.setText(q.options.size() > 3 ? q.options.get(3) : "");
        rgOptions.clearCheck();

        btnNext.setText(index == questions.size() - 1 ? "Finish" : "Next");
        
        // Start the 10-minute quiz timer only once when the first question appears
        if (index == 0 && timer == null) {
            startTimer();
        }
    }

    private void resetScores() {
        index = 0;
        score = 0;
        quantCorrect = 0;
        quantTotal = 0;
        logicalCorrect = 0;
        logicalTotal = 0;
        verbalCorrect = 0;
        verbalTotal = 0;
    }

    private void finishQuiz() {
        cancelTimer();

        int total = questions != null ? questions.size() : 0;
        int correct = score;
        int unattempted = Math.max(0, total - index);
        int incorrect = Math.max(0, index - score);

        // Sectional totals for the attempted questions or entire set
        int qTotal = 0, lTotal = 0, vTotal = 0;
        if (questions != null) {
            for (int i = 0; i < index; i++) {
                Question q = questions.get(i);
                String section = q.section != null ? q.section : "";
                if (section.contains("Quantitative")) qTotal++;
                else if (section.contains("Logical")) lTotal++;
                else if (section.contains("Verbal")) vTotal++;
            }
        }

        if (isMock) {
            Intent intent = new Intent(this, MockTestResultActivity.class);
            // ... (rest of the code)
            startActivity(intent);
        } else {
            Toast.makeText(this, "Quiz finished! Score: " + score + "/" + total, Toast.LENGTH_LONG).show();
        }

        // Handle Achievements
        if (total > 0 && score == total) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_PERFECT_SCORE);
        }

        long quizDurationMinutes = (System.currentTimeMillis() - quizStartTime) / 60000;
        if (quizDurationMinutes < 5 && total >= 10) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_FAST_LEARNER);
        }

        if (qTotal > 0 && quantCorrect == qTotal) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_QUANT_MASTER);
        }
        if (lTotal > 0 && logicalCorrect == lTotal) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_LOGICAL_GURU);
        }
        if (vTotal > 0 && verbalCorrect == vTotal) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_VERBAL_ACE);
        }

        updateStreak();
        finish();
    }

    private void updateStreak() {
        AchievementManager.updateStreak(this);
    }

    private void onNextClicked() {
        int selectedId = rgOptions.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Select an option", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedIndex = selectedId == R.id.rb1 ? 0 :
                selectedId == R.id.rb2 ? 1 :
                        selectedId == R.id.rb3 ? 2 : 3;

        Question currentQ = questions.get(index);
        String section = currentQ.section != null ? currentQ.section : "";
        boolean isCorrect = (selectedIndex == currentQ.correctIndex);

        if (isCorrect) {
            score++;
            if (section.contains("Quantitative")) quantCorrect++;
            else if (section.contains("Logical")) logicalCorrect++;
            else if (section.contains("Verbal")) verbalCorrect++;
        }

        index++;
        showQuestion();
    }

    private void startTimer() {
        // Dynamic timer: 1 minute per question
        // Mock (50 q) = 50 min, Practice (15 q) = 15 min
        int totalQuestions = questions != null ? questions.size() : (isMock ? 50 : 15);
        long quizTimeMs = totalQuestions * 60 * 1000L;
        
        timer = new CountDownTimer(quizTimeMs, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long totalSeconds = millisUntilFinished / 1000L;
                long minutes = totalSeconds / 60;
                long seconds = totalSeconds % 60;
                txtTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                txtTimer.setText("00:00");
                Toast.makeText(QuizActivity.this, "Time's up! Quiz ended.", Toast.LENGTH_SHORT).show();
                finishQuiz();
            }
        }.start();
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        super.onDestroy();
    }

    private void setUiEnabled(boolean enabled) {
        btnNext.setEnabled(enabled);
        btnHint.setEnabled(enabled);
        btnExplanation.setEnabled(enabled);
        rb1.setEnabled(enabled);
        rb2.setEnabled(enabled);
        rb3.setEnabled(enabled);
        rb4.setEnabled(enabled);
    }
}
