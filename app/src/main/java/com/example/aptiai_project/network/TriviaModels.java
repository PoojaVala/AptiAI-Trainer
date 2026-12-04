package com.example.aptiai_project.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TriviaModels {

    public static class TriviaResponse {
        @SerializedName("response_code")
        public int responseCode;

        @SerializedName("results")
        public List<TriviaResult> results;
    }

    public static class TriviaResult {
        @SerializedName("category")
        public String category;

        @SerializedName("difficulty")
        public String difficulty;

        @SerializedName("question")
        public String question;

        @SerializedName("correct_answer")
        public String correctAnswer;

        @SerializedName("incorrect_answers")
        public List<String> incorrectAnswers;
    }
}

