package com.example.aptiai_project;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AiSessionActivity extends AppCompatActivity {

    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;
    private static final int SPEECH_FALLBACK_CODE = 101;
    
    private SpeechRecognizer speechRecognizer;
    private Intent speechRecognizerIntent;
    private TextToSpeech tts;
    private boolean isListening = false;

    private TextView tvStatus, tvTimer;
    private View micBtnCard;
    private WaveformView waveformVisualizer;
    
    private RecyclerView rvChat;
    private ChatAdapter chatAdapter;
    private List<ChatAdapter.ChatMessage> chatMessages = new ArrayList<>();

    private String[] interviewQuestions;
    private String[] properAnswers;
    private String[] talkingPoints;
    private int currentQuestionIndex = 0;
    private int totalScore = 0;
    private int totalFillerWords = 0;
    private long speechStartTime = 0;
    private List<Integer> wpmHistory = new ArrayList<>();
    
    private String interviewType;
    private String interviewLevel;
    private String resumeText;
    private CountDownTimer sessionTimer;
    
    private GenerativeModelFutures model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_session);

        interviewType = getIntent().getStringExtra("interview_type");
        if (interviewType == null) interviewType = "HR";
        
        interviewLevel = getIntent().getStringExtra("interview_level");
        if (interviewLevel == null) interviewLevel = "Entry";

        resumeText = getIntent().getStringExtra("resume_text");

        loadQuestionsForType(interviewType, interviewLevel);

        tvStatus = findViewById(R.id.tvStatus);
        tvTimer = findViewById(R.id.tvTimer);
        micBtnCard = findViewById(R.id.micBtnCard);
        rvChat = findViewById(R.id.rvChat);
        waveformVisualizer = findViewById(R.id.waveformVisualizer);

        chatAdapter = new ChatAdapter(chatMessages);
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setAdapter(chatAdapter);

        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        // Initialize Gemini
        GenerativeModel gm = new GenerativeModel("gemini-1.5-flash", BuildConfig.GEMINI_API_KEY);
        model = GenerativeModelFutures.from(gm);

        // Initialize TTS
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {}

                    @Override
                    public void onDone(String utteranceId) {
                        if ("FeedbackID".equals(utteranceId)) {
                            runOnUiThread(() -> nextQuestion());
                        }
                    }

                    @Override
                    public void onError(String utteranceId) {}
                });

                // Start first question and timer after TTS is ready
                startInterview();
                startSessionTimer();
            }
        });

        checkPermission();
        setupSpeechRecognizer();

        micBtnCard.setOnClickListener(v -> toggleListening());
        findViewById(R.id.btnHint).setOnClickListener(v -> showHint());
    }

    private void showHint() {
        if (talkingPoints != null && currentQuestionIndex < talkingPoints.length) {
            String hint = talkingPoints[currentQuestionIndex];
            addMessage("Hint: Try to mention " + hint, false);
            Toast.makeText(this, "Hint added to chat", Toast.LENGTH_SHORT).show();
        }
    }

    private void startInterview() {
        if (resumeText != null && !resumeText.isEmpty() && "Technical".equals(interviewType)) {
            generateResumeBasedQuestions();
        } else {
            new Handler().postDelayed(() -> speakAndShowQuestion(interviewQuestions[currentQuestionIndex]), 500);
        }
    }

    private void generateResumeBasedQuestions() {
        tvStatus.setText("Tailoring questions to your resume...");
        
        String prompt = "Generate 5 technical interview questions for a " + interviewLevel + 
                " level position, based on this resume content: " + resumeText + 
                ". Return ONLY the questions, one per line, no numbering.";

        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        ListenableFuture<GenerateContentResponse> responseFuture = model.generateContent(content);

        Futures.addCallback(responseFuture, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String text = result.getText();
                if (text != null) {
                    interviewQuestions = text.split("\n");
                    // Filter out empty lines
                    List<String> validQuestions = new ArrayList<>();
                    for (String q : interviewQuestions) {
                        if (!q.trim().isEmpty()) validQuestions.add(q.trim());
                    }
                    interviewQuestions = validQuestions.toArray(new String[0]);
                    
                    // Reset index and start
                    currentQuestionIndex = 0;
                    runOnUiThread(() -> speakAndShowQuestion(interviewQuestions[currentQuestionIndex]));
                }
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    Toast.makeText(AiSessionActivity.this, "Failed to tailor questions, using defaults", Toast.LENGTH_SHORT).show();
                    speakAndShowQuestion(interviewQuestions[currentQuestionIndex]);
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void speakAndShowQuestion(String text) {
        addMessage(text, false);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "QuestionID");
        tvStatus.setText("Question " + (currentQuestionIndex + 1) + " of " + interviewQuestions.length);
    }

    private void startSessionTimer() {
        // 5 minute interview session
        sessionTimer = new CountDownTimer(300000, 1000) {
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            public void onFinish() {
                tvTimer.setText("00:00");
                finishInterview();
            }
        }.start();
    }

    private void setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    tvStatus.setText("Listening...");
                    waveformVisualizer.setVisibility(View.VISIBLE);
                    speechStartTime = System.currentTimeMillis();
                }

                @Override public void onBeginningOfSpeech() {}
                @Override
                public void onRmsChanged(float rmsdB) {
                    waveformVisualizer.updateAmplitude(rmsdB);
                }
                @Override public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {
                    isListening = false;
                    tvStatus.setText("Processing...");
                    micBtnCard.setBackgroundTintList(null);
                    waveformVisualizer.clear();
                    waveformVisualizer.setVisibility(View.GONE);
                }

                @Override
                public void onError(int error) {
                    isListening = false;
                    tvStatus.setText("Try again. (Error: " + error + ")");
                    micBtnCard.setBackgroundTintList(null);
                    waveformVisualizer.clear();
                    waveformVisualizer.setVisibility(View.GONE);
                }

                @Override
                public void onResults(Bundle results) {
                    ArrayList<String> data = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (data != null && !data.isEmpty()) {
                        handleUserResponse(data.get(0));
                    }
                }

                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }
    }

    private void toggleListening() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            if (isListening) {
                speechRecognizer.stopListening();
                isListening = false;
                micBtnCard.setBackgroundTintList(null);
            } else {
                speechRecognizer.startListening(speechRecognizerIntent);
                isListening = true;
                micBtnCard.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.RED));
            }
        } else {
            // Use Intent Fallback if Speech Service is missing
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your answer...");
            try {
                startActivityForResult(intent, SPEECH_FALLBACK_CODE);
            } catch (Exception e) {
                Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_FALLBACK_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                handleUserResponse(result.get(0));
            }
        }
    }

    private void handleUserResponse(String response) {
        addMessage(response, true);
        
        // Generate feedback for the current answer
        String feedback = analyzeResponse(response);
        
        // Add follow-up question using Gemini
        generateFollowUp(response, feedback);
    }

    private void generateFollowUp(String userResponse, String feedback) {
        tvStatus.setText("AI is thinking...");

        String levelDisplay = getIntent().getStringExtra("interview_level_display");
        if (levelDisplay == null) levelDisplay = "Entry-level";

        String prompt = "You are an expert interviewer for " + interviewType + " at " + levelDisplay + " level. " +
                "The candidate just answered: '" + userResponse + "' for the question: '" + 
                interviewQuestions[currentQuestionIndex] + "'. " +
                "Based on their answer and this feedback: '" + feedback + "', " +
                "provide a short, encouraging follow-up question. " +
                (interviewType.equals("Google") || interviewType.equals("Amazon") || interviewLevel.equals("L3") || interviewLevel.equals("L4") ? "Make it very challenging, probing for depth and senior-level thinking. " : "") +
                "Keep it under 30 words.";

        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        ListenableFuture<GenerateContentResponse> responseFuture = model.generateContent(content);
        
        Futures.addCallback(responseFuture, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String followUp = result.getText();
                runOnUiThread(() -> {
                    addMessage("AI Feedback: " + feedback.split("\n\n")[0], false);
                    addMessage(followUp, false);
                    tts.speak(feedback.split("\n\n")[0] + ". " + followUp, TextToSpeech.QUEUE_FLUSH, null, "FeedbackID");
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    addMessage("AI Feedback: " + feedback.split("\n\n")[0], false);
                    tts.speak(feedback.split("\n\n")[0], TextToSpeech.QUEUE_FLUSH, null, "FeedbackID");
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private String analyzeResponse(String response) {
        long durationMillis = System.currentTimeMillis() - speechStartTime;
        float durationMinutes = durationMillis / 60000f;
        
        String lowerResponse = response.toLowerCase();
        String[] words = lowerResponse.split("\\s+");
        int wordCount = words.length;

        // Calculate WPM
        int wpm = durationMinutes > 0 ? (int) (wordCount / durationMinutes) : 0;
        if (wpm > 0) wpmHistory.add(wpm);

        // Count filler words
        String[] fillers = {"um", "uh", "like", "actually", "basically", "so"};
        int fillerCount = 0;
        for (String word : words) {
            for (String filler : fillers) {
                if (word.equals(filler)) {
                    fillerCount++;
                    break;
                }
            }
        }
        totalFillerWords += fillerCount;
        
        String proper = (properAnswers != null && currentQuestionIndex < properAnswers.length) 
                ? properAnswers[currentQuestionIndex] : "";
        String lowerProper = proper.toLowerCase();

        // Simple content analysis
        String[] properKeywords = lowerProper.replaceAll("[^a-z ]", "").split("\\s+");
        int matchCount = 0;
        int meaningfulWords = 0;
        for (String word : properKeywords) {
            if (word.length() > 3) {
                meaningfulWords++;
                if (lowerResponse.contains(word)) {
                    matchCount++;
                }
            }
        }
        
        float matchRatio = meaningfulWords > 0 ? (float) matchCount / meaningfulWords : 0;
        
        StringBuilder feedback = new StringBuilder();
        
        // Pace Feedback
        if (wpm > 160) feedback.append("You're speaking a bit fast. Try to slow down. ");
        else if (wpm < 80 && wordCount > 5) feedback.append("Try to speak a bit more fluently. ");
        
        // Filler Feedback
        if (fillerCount > 2) feedback.append("Watch out for filler words like 'um' or 'like'. ");

        // Content Feedback
        if (wordCount < 5) {
            feedback.append("Your answer was very short. Elaborate more.");
            totalScore += 5;
        } else if (matchRatio > 0.4) {
            feedback.append("Excellent! You hit the key points.");
            totalScore += 25;
        } else {
            feedback.append("Good effort, but try to include more technical details.");
            totalScore += 15;
        }

        return "AI Feedback: " + feedback.toString() + "\n\nProper Answer: " + proper;
    }

    private void addMessage(String text, boolean isUser) {
        chatMessages.add(new ChatAdapter.ChatMessage(text, isUser));
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        rvChat.scrollToPosition(chatMessages.size() - 1);
    }

    private void nextQuestion() {
        currentQuestionIndex++;
        if (currentQuestionIndex < interviewQuestions.length) {
            speakAndShowQuestion(interviewQuestions[currentQuestionIndex]);
        } else {
            finishInterview();
        }
    }

    private void finishInterview() {
        int avgWpm = 0;
        if (!wpmHistory.isEmpty()) {
            int sum = 0;
            for (int w : wpmHistory) sum += w;
            avgWpm = sum / wpmHistory.size();
        }

        // Handle Achievements
        AchievementManager.incrementInterviewCount(this);
        if (totalScore >= 90) { // A high bar for AI interviews
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_PERFECT_SCORE);
        }
        if (avgWpm >= 130 && avgWpm <= 170) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_FAST_LEARNER);
        }
        if (avgWpm >= 130 && avgWpm <= 170) {
            AchievementManager.unlockAchievement(this, AchievementManager.KEY_FAST_LEARNER);
        }
        AchievementManager.updateStreak(this);

        Intent intent = new Intent(this, InterviewFeedbackActivity.class);
        intent.putExtra("score", Math.min(totalScore, 100));
        intent.putExtra("avg_wpm", avgWpm);
        intent.putExtra("filler_count", totalFillerWords);
        intent.putExtra("interview_type", interviewType);
        
        // Final AI evaluation prompt
        String evaluationPrompt = "Evaluate this interview performance for a " + interviewType + " role. " +
                "Score: " + totalScore + "/100, Average Pace: " + avgWpm + " WPM, Filler Words: " + totalFillerWords + ". " +
                "Provide a 3-sentence summary of strengths and areas for improvement.";

        Content content = new Content.Builder().addText(evaluationPrompt).build();
        ListenableFuture<GenerateContentResponse> responseFuture = model.generateContent(content);

        Futures.addCallback(responseFuture, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                intent.putExtra("ai_summary", result.getText());
                runOnUiThread(() -> {
                    startActivity(intent);
                    finish();
                });
            }

            @Override
            public void onFailure(Throwable t) {
                intent.putExtra("ai_summary", "Great effort! Focus on clarity and reducing filler words.");
                runOnUiThread(() -> {
                    startActivity(intent);
                    finish();
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void loadQuestionsForType(String type, String level) {
        switch (type) {
            case "Technical":
                if (level.equals("Senior")) {
                    interviewQuestions = new String[]{
                            "How do you design a system to handle 1 million concurrent users?",
                            "Explain the difference between Optimistic and Pessimistic locking.",
                            "How do you ensure data consistency in a microservices architecture?",
                            "Describe your experience with CI/CD and DevOps practices.",
                            "What are the trade-offs between Monolithic and Microservices architectures?",
                            "How do you approach refactoring a large legacy codebase?",
                            "Explain the internals of the Java Garbage Collector.",
                            "How do you handle security vulnerabilities in a production environment?"
                    };
                    properAnswers = new String[]{
                            "Mention load balancing, horizontal scaling, caching strategies (Redis), and database sharding.",
                            "Optimistic locking assumes no conflict and checks on commit; Pessimistic locks the record until transaction completion.",
                            "Use Saga patterns, 2-phase commits, or eventual consistency with event-driven architectures.",
                            "Automation of builds, tests, and deployments to reduce manual errors and increase velocity.",
                            "Monoliths are simpler to develop and deploy; microservices offer better scalability and technology diversity but add complexity.",
                            "Identify pain points, write tests first, refactor in small increments, and ensure no regressions.",
                            "Talk about generations (Young, Old), stop-the-world events, and different collectors like G1 or ZGC.",
                            "Regular audits, dependency scanning, following OWASP guidelines, and quick patch management."
                    };
                    talkingPoints = new String[]{
                            "Scalability, caching, sharding",
                            "Concurrency, locking mechanisms, performance",
                            "Microservices, Sagas, eventual consistency",
                            "Automation, velocity, reliability",
                            "Architecture trade-offs, complexity vs scalability",
                            "Testing, incremental changes, legacy code",
                            "JVM internals, G1 collector, memory management",
                            "Security, vulnerability management, compliance"
                    };
                } else {
                    interviewQuestions = new String[]{
                            "What is the difference between a Class and an Object?",
                            "Explain the concept of Polymorphism.",
                            "How does memory management work in Java?",
                            "What is a REST API?",
                            "What are the main principles of OOPS?",
                            "Explain the difference between SQL and NoSQL databases.",
                            "What is a deadlock in multithreading?",
                            "What is the difference between JVM, JRE, and JDK?"
                    };
                    properAnswers = new String[]{
                            "A class is a blueprint from which objects are created. An object is an instance of a class representing a real-world entity.",
                            "Polymorphism allows objects to take many forms, achieved through method overloading and overriding.",
                            "Java uses automatic memory management via the Garbage Collector, which deallocates memory for unreachable objects.",
                            "A REST API is an architectural style for networked applications using HTTP requests (GET, POST, etc.) to handle data.",
                            "The four main principles are Encapsulation, Abstraction, Inheritance, and Polymorphism.",
                            "SQL databases are relational with predefined schemas; NoSQL databases are non-relational with dynamic schemas.",
                            "A deadlock is a situation where two or more threads are blocked forever, waiting for each other to release resources.",
                            "JDK is for development, JRE is for running Java apps, and JVM is the engine that executes bytecode."
                    };
                    talkingPoints = new String[]{
                            "blueprints, instances, memory allocation",
                            "overloading, overriding, dynamic binding",
                            "Garbage Collector, Heap vs Stack, memory deallocation",
                            "HTTP methods, Statelessness, JSON vs XML",
                            "Encapsulation, Abstraction, Inheritance, Polymorphism",
                            "Relational tables, Schemas, Scalability differences",
                            "Circular wait, Resource locking, Synchronization",
                            "Runtime environment, Development kit, Virtual machine execution"
                    };
                }
                break;
            case "Stress":
                interviewQuestions = new String[]{
                        "Why should I hire you over someone with more experience?",
                        "Tell me about a time you failed miserably.",
                        "What would you do if you realized your manager was wrong?",
                        "How do you handle working under extreme pressure?",
                        "Describe a situation where you had to make a very difficult decision.",
                        "How do you deal with criticism from your peers?",
                        "What will you do if you don't get this job?",
                        "How do you handle a situation where you have a conflict with your supervisor?"
                };
                properAnswers = new String[]{
                        "Explain how your adaptability and fresh perspective complement your strong drive to learn and contribute.",
                        "Share a real mistake, show you took responsibility, and explain what you learned to prevent it from happening again.",
                        "Approach them privately, present data respectfully, and follow their final decision while ensuring concerns are voiced.",
                        "Mention staying calm, breaking down tasks, prioritizing, and maintaining clear communication with the team.",
                        "Describe analyzing impact and choosing the option that provides the most value, even if it was a difficult trade-off.",
                        "View it as growth. Listen objectively, ask for specific examples, and work on areas of improvement.",
                        "I will ask for feedback to improve, continue refining my skills, and look for other opportunities where I can contribute.",
                        "I would seek a private discussion to understand their perspective, present my points calmly with evidence, and find a professional resolution."
                };
                talkingPoints = new String[]{
                        "Adaptability, fresh perspective, eager to learn",
                        "Accountability, specific lessons learned, resilience",
                        "Professionalism, private discussion, data-backed arguments",
                        "Prioritization, staying calm, effective communication",
                        "Impact analysis, data-driven choice, logical trade-offs",
                        "Growth mindset, objectivity, actionable improvement",
                        "Persistence, feedback seeking, self-reflection",
                        "Active listening, perspective-taking, conflict resolution"
                };
                break;
            case "Behavioral":
                interviewQuestions = new String[]{
                        "Tell me about a time you worked in a team conflict.",
                        "Give an example of a goal you reached and how you achieved it.",
                        "Describe a situation where you had to lead a project.",
                        "How do you handle disagreement with a colleague?",
                        "Tell me about a time you went above and beyond for a task.",
                        "Describe how you prioritize your work when facing multiple deadlines.",
                        "Tell me about a time you had to learn a new technology quickly.",
                        "How do you handle a situation where a team member is not contributing?"
                };
                properAnswers = new String[]{
                        "Describe facilitating a meeting where everyone shared views to reach a compromise combining project strengths.",
                        "Mention a specific goal (like learning a new skill), your structured approach, and the successful outcome.",
                        "Talk about assigning roles based on strengths, setting clear milestones, and ensuring the team stayed on track.",
                        "Focus on professional issues, seek common ground, and find solutions that benefit the project goal.",
                        "Describe staying late or putting in extra effort to solve a critical issue and ensure long-term stability.",
                        "Mention tools like the Eisenhower Matrix to categorize tasks by urgency and importance to manage time effectively.",
                        "Describe a project where you picked up a new framework or language by using documentation, tutorials, and building a small prototype.",
                        "I would talk to them privately to understand any issues they might be facing, offer support, and re-iterate the team's goals."
                };
                talkingPoints = new String[]{
                        "Communication, mediation, final compromise",
                        "SMART goals, planning, measurable results",
                        "Delegation, milestones, team motivation",
                        "Active listening, focus on goals, mutual respect",
                        "Initiative, extra effort, positive outcome",
                        "Time management tools, Eisenhower Matrix, deadlines",
                        "Self-learning, documentation, prototyping",
                        "Private discussion, empathy, reinforcing team goals"
                };
                break;
            default: // HR
                interviewQuestions = new String[]{
                        "Can you tell me about yourself?",
                        "What are your greatest strengths and weaknesses?",
                        "Why do you want to work at this company?",
                        "Where do you see yourself in five years?",
                        "What motivates you to perform your best at work?",
                        "How do you handle stress and pressure?",
                        "What are your salary expectations?",
                        "Do you have any questions for us?"
                };
                properAnswers = new String[]{
                        "Briefly summarize your background, key skills in Java/Android, and your passion for solving problems.",
                        "Identify analytical thinking as a strength and mention a weakness like over-attention to detail, which you manage with milestones.",
                        "Highlight your alignment with the company's innovation and how your skills can solve their specific challenges.",
                        "Express your goal to grow into a senior role or lead, contributing to large-scale projects and mentoring others.",
                        "Mention the satisfaction of solving challenges and seeing your work make a positive impact on end users.",
                        "Talk about staying organized, using to-do lists, and practicing mindfulness to stay focused during busy periods.",
                        "Mention that you are open to negotiation based on the role's responsibilities and industry standards.",
                        "Ask about the team culture, the most challenging aspect of the role, or the company's vision for the next few years."
                };
                talkingPoints = new String[]{
                        "Background, relevant skills, passion for Android",
                        "Analytical thinking, time management, areas for growth",
                        "Company values, innovation, skill alignment",
                        "Long-term growth, leadership, mentoring others",
                        "Problem solving, user impact, personal growth",
                        "Organization, mindfulness, focus under pressure",
                        "Industry standards, flexibility, value proposition",
                        "Team culture, challenges, company vision"
                };
                break;
            case "Google":
                interviewQuestions = new String[]{
                        "How would you explain a complex technical concept to a non-technical person?",
                        "What is your favorite Google product and how would you improve it?",
                        "Tell me about a time you solved a difficult problem with an unconventional solution.",
                        "How do you ensure your code is scalable and maintainable?",
                        "How do you handle ambiguity in a project?",
                        "Describe your experience with large-scale distributed systems.",
                        "What does 'Googlyness' mean to you?",
                        "How do you approach testing in your development process?"
                };
                properAnswers = new String[]{
                        "Use analogies, avoid jargon, and focus on the 'why' and the impact rather than the 'how'.",
                        "Pick a product (e.g., Maps), mention its utility, and suggest a feature (e.g., better offline AR) based on user needs.",
                        "Explain the problem, your creative approach, the data used to justify it, and the successful outcome.",
                        "By following SOLID principles, writing clean code, using design patterns, and performing regular code reviews.",
                        "By breaking down the problem, seeking clarification, making documented assumptions, and iterating quickly.",
                        "Talk about CAP theorem, load balancing, sharding, and latency vs throughput trade-offs.",
                        "It means being humble, helpful, taking action, and thriving in a collaborative, fast-paced environment.",
                        "Using a mix of Unit, Integration, and UI tests, following the testing pyramid to ensure reliability."
                };
                talkingPoints = new String[]{
                        "Simplicity, analogies, user-centric communication",
                        "Product sense, critical thinking, user experience",
                        "Creativity, data-driven, problem-solving",
                        "Scalability, SOLID principles, maintainability",
                        "Ambiguity, iteration, clarification",
                        "Distributed systems, trade-offs, scalability",
                        "Cultural fit, collaboration, humility",
                        "Testing pyramid, reliability, automation"
                };
                break;
            case "Amazon":
                interviewQuestions = new String[]{
                        "Tell me about a time you had to make a decision without all the information.",
                        "How do you handle a situation where a project is falling behind schedule?",
                        "Give an example of when you showed 'Customer Obsession'.",
                        "Tell me about a time you had a disagreement with your manager. How did you handle it?",
                        "Describe a situation where you 'Dived Deep' into a problem.",
                        "How do you ensure you are 'Delivering Results' under tight deadlines?",
                        "Tell me about a time you took 'Ownership' of something outside your responsibility.",
                        "How do you handle failure in a professional setting?"
                };
                properAnswers = new String[]{
                        "Explain using available data, making an educated guess, and being ready to pivot if new info emerges.",
                        "Prioritize critical path items, communicate early with stakeholders, and see if more resources can be allocated.",
                        "Mention a time you went above and beyond to solve a customer's problem or improved a feature based on feedback.",
                        "Have a backbone, disagree respectfully with data, and once a decision is made, commit to it fully.",
                        "Describe a technical bug or process issue where you didn't stop at the surface but found the root cause.",
                        "Focus on high-impact tasks, eliminate distractions, and work efficiently to meet the commitment.",
                        "Mention a gap you noticed in a project and how you stepped in to fix it without being asked.",
                        "Acknowledge the failure, analyze the root cause, and implement a process to ensure it doesn't happen again."
                };
                talkingPoints = new String[]{
                        "Bias for action, calculated risk, adaptability",
                        "Prioritization, communication, resource management",
                        "Customer obsession, empathy, long-term value",
                        "Have a backbone, disagree and commit, data-backed",
                        "Dive deep, root cause analysis, persistence",
                        "Deliver results, efficiency, accountability",
                        "Ownership, initiative, proactive behavior",
                        "Learning from failure, resilience, process improvement"
                };
                break;
            case "TCS":
                interviewQuestions = new String[]{
                        "What do you know about TCS and its recent achievements?",
                        "Are you willing to relocate to any location in India?",
                        "How would you handle a shift to a new technology that you have no experience in?",
                        "Tell me about your final year project. What was your role?",
                        "Why do you think TCS is the right place for your career start?",
                        "How do you handle working in a large team with diverse backgrounds?",
                        "What are your views on continuous learning in the IT industry?",
                        "Do you have any experience with Agile or Scrum methodologies?"
                };
                properAnswers = new String[]{
                        "Mention their global presence, focus on digital transformation, and recent large-scale project wins.",
                        "Yes, I am flexible and open to relocating to gain diverse work experience and contribute to the company.",
                        "I would leverage my strong fundamentals and use TCS's internal training resources to learn quickly.",
                        "Clearly explain the project's goal, the technology used, and your specific contributions to the modules.",
                        "Highlight TCS's training programs, global exposure, and the variety of domains they work in.",
                        "Focus on clear communication, mutual respect, and aligning on common project goals.",
                        "It is essential. I stay updated with latest trends via online courses, blogs, and hands-on projects.",
                        "Explain the basic concepts of sprints, daily stand-ups, and iterative development if you've used them."
                };
                talkingPoints = new String[]{
                        "TCS history, digital services, global reach",
                        "Flexibility, relocation, commitment",
                        "Learning agility, fundamentals, resourcefulness",
                        "Project details, individual role, technical stack",
                        "Training, career growth, stability",
                        "Teamwork, diversity, communication",
                        "Continuous learning, industry trends, adaptability",
                        "Agile, Scrum, iterative delivery"
                };
                break;
        }
    }

    private void checkPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO_PERMISSION);
        }
    }

    @Override
    protected void onDestroy() {
        if (speechRecognizer != null) speechRecognizer.destroy();
        if (sessionTimer != null) sessionTimer.cancel();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
