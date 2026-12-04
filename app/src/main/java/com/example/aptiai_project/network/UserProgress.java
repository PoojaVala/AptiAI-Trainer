package com.example.aptiai_project.network;

import com.google.gson.annotations.SerializedName;

public class UserProgress {
    @SerializedName("email")
    public String email;

    @SerializedName("topic")
    public String topic;

    @SerializedName("score")
    public int score;

    @SerializedName("totalQuestions")
    public int totalQuestions;

    public UserProgress(String email, String topic, int score, int totalQuestions) {
        this.email = email;
        this.topic = topic;
        this.score = score;
        this.totalQuestions = totalQuestions;
    }
}
