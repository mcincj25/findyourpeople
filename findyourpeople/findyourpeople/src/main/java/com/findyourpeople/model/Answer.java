package com.findyourpeople.model;

//Represents a single response to a survey question.
public class Answer {
    private final String questionId;
    private final String value;

    public Answer(String questionId, String value) {
        this.questionId = questionId;
        this.value = value;
    }

    public String getQuestionId() {
        return questionId;
    }

    public String getValue() {
        return value;
    }
}
