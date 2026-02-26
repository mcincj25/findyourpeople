package com.findyourpeople.matching;

import com.findyourpeople.model.Person;
import com.findyourpeople.survey.Survey;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

//Suggests an activity for a group based on combined survey answers.

public class ActivitySuggester {
    private final Survey survey;

    public ActivitySuggester(Survey survey) {
        this.survey = survey;
    }


     // Returns a suggested activity for the given group.

    public String suggest(List<Person> group) {
        if (group == null || group.isEmpty()) return "Grab coffee and chat!";

        Map<String, Long> studyEnv = modeByQuestion(group, "study_env");
        Map<String, Long> interests = modeByQuestion(group, "interests");
        Map<String, Long> bestTime = modeByQuestion(group, "best_time");
        Map<String, Long> activityType = modeByQuestion(group, "activity_type");

        String env = topMode(studyEnv);
        String interest = topMode(interests);
        String time = topMode(bestTime);
        String type = topMode(activityType);

        return mapToActivity(env, interest, time, type);
    }

    private Map<String, Long> modeByQuestion(List<Person> group, String questionId) {
        return group.stream()
                .map(p -> p.getAnswer(questionId))
                .filter(v -> v != null && !v.isEmpty())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    private String topMode(Map<String, Long> counts) {
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("");
    }

    private String mapToActivity(String env, String interest, String time, String type) {
        if ("study".equals(type)) {
            return switch (env) {
                case "library" -> "Study session at the library";
                case "cafe" -> "Study together at a campus cafe";
                case "dorm" -> "Study group in a dorm common room";
                case "outdoor" -> "Outdoor study session (bring blankets!)";
                default -> "Study session - pick a spot together";
            };
        }
        if ("casual_hangout".equals(type)) {
            return switch (interest) {
                case "sports" -> "Watch a game or play pickup together";
                case "arts" -> "Visit a museum or art exhibit";
                case "gaming" -> "Gaming session - bring controllers";
                case "hiking" -> "Hike a nearby trail";
                case "music" -> "Jam session or concert night";
                case "reading" -> "Book club or quiet hangout";
                default -> "Casual hangout - grab food and chill";
            };
        }
        if ("exercise".equals(type)) {
            return "Gym session, run, or group workout";
        }
        if ("food".equals(type)) {
            return "Go out for food - restaurant or cooking together";
        }
        if ("events".equals(type)) {
            return "Find a campus or local event to attend together";
        }
        return "Grab coffee and chat - get to know each other!";
    }
}
