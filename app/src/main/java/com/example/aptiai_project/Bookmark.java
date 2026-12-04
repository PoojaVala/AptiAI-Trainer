package com.example.aptiai_project;

public class Bookmark {
    private String id;
    private String category;
    private String question;
    private String solution;

    public Bookmark(String id, String category, String question, String solution) {
        this.id = id;
        this.category = category;
        this.question = question;
        this.solution = solution;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getQuestion() { return question; }
    public String getSolution() { return solution; }
}
