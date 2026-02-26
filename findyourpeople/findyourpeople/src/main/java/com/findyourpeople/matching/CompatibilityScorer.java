package com.findyourpeople.matching;

import com.findyourpeople.model.Person;
import com.findyourpeople.model.Question;
import com.findyourpeople.survey.Survey;


 //Computes pairwise compatibility (0-100) between two people based on survey answers.
 //Uses similarity scoring: same answers = better match.

public class CompatibilityScorer {
    private final Survey survey;
    private final java.util.Map<String, Double> questionWeights;

    public CompatibilityScorer(Survey survey) {
        this.survey = survey;
        this.questionWeights = defaultWeights();
    }

    private java.util.Map<String, Double> defaultWeights() {
        java.util.Map<String, Double> w = new java.util.HashMap<>();
        w.put("study_env", 1.5);
        w.put("interests", 2.0);
        w.put("best_time", 1.0);
        w.put("group_size", 0.5);
        w.put("activity_type", 2.0);
        return w;
    }

    //Returns compatibility score 0-100 for the pair (a, b).

    public int score(Person a, Person b) {
        if (a == b) return 100;

        double totalWeight = 0;
        double weightedSum = 0;

        for (Question q : survey.getQuestions()) {
            double weight = questionWeights.getOrDefault(q.getId(), 1.0);
            totalWeight += weight;

            String ansA = a.getAnswer(q.getId());
            String ansB = b.getAnswer(q.getId());

            if (ansA == null || ansB == null) continue;

            double rawScore = scoreAnswers(ansA, ansB, q.getType());
            weightedSum += weight * rawScore;
        }

        if (totalWeight == 0) return 50;

        double normalized = weightedSum / totalWeight;
        return Math.max(0, Math.min(100, (int) Math.round(normalized * 100)));
    }


     //Returns 0-1 similarity for two answers. Same = 1, adjacent/compatible = partial, different = 0.
    private double scoreAnswers(String a, String b, String type) {
        if (a.equals(b)) return 1.0;

        if ("scale".equals(type)) {
            try {
                int va = Integer.parseInt(a);
                int vb = Integer.parseInt(b);
                int diff = Math.abs(va - vb);
                return Math.max(0, 1.0 - diff * 0.25);
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        // multiple_choice: different = no match
        return 0;
    }
}
