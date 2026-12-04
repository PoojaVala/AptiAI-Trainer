package com.example.aptiai_project;

import java.util.List;

public class Question {
    public final String prompt;
    public final List<String> options;
    public final int correctIndex;
    public final List<String> hintSteps;
    public final String explanation;
    public String section; // Added for sectional analysis

    public Question(String prompt, List<String> options, int correctIndex, List<String> hintSteps, String explanation) {
        this.prompt = prompt;
        this.options = options;
        this.correctIndex = correctIndex;
        this.hintSteps = hintSteps;
        this.explanation = explanation;
    }

    public Question(String prompt, List<String> options, int correctIndex, List<String> hintSteps, String explanation, String section) {
        this(prompt, options, correctIndex, hintSteps, explanation);
        this.section = section;
    }
}
