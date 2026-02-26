package com.findyourpeople.model;

// Represents a survey question.

public class Question {
    private final String id;
    private final String text;
    private final String type;
    private final String[] options;

    public Question(String id, String text, String type) {
        this(id, text, type, null);
    }

    public Question(String id, String text, String type, String[] options) {
        this.id = id;
        this.text = text;
        this.type = type;
        this.options = options;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getType() {
        return type;
    }

    public String[] getOptions() {
        return options;
    }
}
