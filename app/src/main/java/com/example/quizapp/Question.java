package com.example.quizapp;

import java.util.List;

public class Question {
    private String questionText;
    private List<String> options;   // ["A. ...", "B. ...", "C. ...", "D. ..."]
    private int correctIndex;       // 0 = A, 1 = B, 2 = C, 3 = D

    public Question(String questionText, List<String> options, int correctIndex) {
        this.questionText = questionText;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public String getQuestionText() { return questionText; }
    public List<String> getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
}