package com.findyourpeople.survey;

import com.findyourpeople.model.Question;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

//Holds survey questions. Creates the default university-student survey.

public class Survey {
    private final List<Question> questions;

    public Survey(List<Question> questions) {
        this.questions = questions != null ? List.copyOf(questions) : List.of();
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }

    //Creates the default survey for university students.

    public static Survey createDefaultSurvey() {
        List<Question> questions = Arrays.asList(
                new Question("study_env", "Where do you prefer to study or work?", "multiple_choice",
                        new String[]{"library", "cafe", "dorm", "outdoor"}),
                new Question("interests", "What are your main interests? (Pick one)", "multiple_choice",
                        new String[]{"sports", "arts", "gaming", "hiking", "music", "reading"}),
                new Question("best_time", "When do you prefer to hang out?", "multiple_choice",
                        new String[]{"morning", "afternoon", "evening", "night_owl"}),
                new Question("group_size", "What size group do you prefer for activities?", "multiple_choice",
                        new String[]{"Small (2–3 people)", "Medium (4–5 people)", "Larger (6+ people)"}),
                new Question("activity_type", "What type of activity do you enjoy most?", "multiple_choice",
                        new String[]{"study", "casual_hangout", "exercise", "food", "events"})
        );
        return new Survey(questions);
    }
}
