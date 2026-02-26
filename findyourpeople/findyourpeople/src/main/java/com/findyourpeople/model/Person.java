package com.findyourpeople.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

//Represents a survey respondent with their answers accountId links to Account when the person has an account.

public class Person {
    private final String id;
    private final String name;
    private final Map<String, String> answers;
    private final String accountId;

    public Person(String id, String name, Map<String, String> answers) {
        this(id, name, answers, null);
    }

    public Person(String id, String name, Map<String, String> answers, String accountId) {
        this.id = id;
        this.name = name;
        this.answers = answers != null ? new HashMap<>(answers) : new HashMap<>();
        this.accountId = accountId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAccountId() { return accountId; }

    public Map<String, String> getAnswers() {
        return Collections.unmodifiableMap(answers);
    }

    public String getAnswer(String questionId) {
        return answers.get(questionId);
    }

    // Creates a copy with updated answers (for edit survey).
    public Person withAnswers(Map<String, String> newAnswers) {
        return new Person(id, name, newAnswers, accountId);
    }
}
