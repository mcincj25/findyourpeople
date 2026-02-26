package com.findyourpeople.matching;

import com.findyourpeople.model.Person;

import java.util.*;

//Forms groups of 3-5 people using a greedy algorithm based on pairwise compatibility.

public class GroupFormer {
    private static final int MIN_GROUP_SIZE = 3;
    private static final int MAX_GROUP_SIZE = 5;

    private final CompatibilityScorer scorer;

    public GroupFormer(CompatibilityScorer scorer) {
        this.scorer = scorer;
    }

    //Partitions people into groups of 3-5, maximizing within-group compatibility.

    public List<List<Person>> formGroups(List<Person> people) {
        if (people == null || people.size() < MIN_GROUP_SIZE) {
            return List.of();
        }

        List<Person> remaining = new ArrayList<>(people);
        List<List<Person>> groups = new ArrayList<>();

        while (remaining.size() >= MIN_GROUP_SIZE) {
            List<Person> group = formOneGroup(remaining);
            groups.add(group);
            remaining.removeAll(group);
        }

        // Attach stragglers (1-2 people) to best-fitting existing group
        if (!remaining.isEmpty()) {
            attachStragglers(groups, remaining);
        }

        return groups;
    }

    private List<Person> formOneGroup(List<Person> pool) {
        if (pool.size() <= MAX_GROUP_SIZE) {
            return new ArrayList<>(pool);
        }

        // Find best pair
        int bestScore = -1;
        Person p1 = null, p2 = null;
        for (Person a : pool) {
            for (Person b : pool) {
                if (a == b) continue;
                int s = scorer.score(a, b);
                if (s > bestScore) {
                    bestScore = s;
                    p1 = a;
                    p2 = b;
                }
            }
        }

        List<Person> group = new ArrayList<>();
        group.add(p1);
        group.add(p2);

        List<Person> candidates = new ArrayList<>(pool);
        candidates.remove(p1);
        candidates.remove(p2);

        // Greedily add best fit until MAX_GROUP_SIZE
        while (group.size() < MAX_GROUP_SIZE && !candidates.isEmpty()) {
            Person best = null;
            int bestAvg = -1;
            for (Person c : candidates) {
                int avg = averageCompatibilityWithGroup(c, group);
                if (avg > bestAvg) {
                    bestAvg = avg;
                    best = c;
                }
            }
            if (best != null) {
                group.add(best);
                candidates.remove(best);
            } else break;
        }

        return group;
    }

    private int averageCompatibilityWithGroup(Person p, List<Person> group) {
        int sum = 0;
        for (Person g : group) {
            sum += scorer.score(p, g);
        }
        return group.isEmpty() ? 0 : sum / group.size();
    }

    private void attachStragglers(List<List<Person>> groups, List<Person> stragglers) {
        for (Person s : stragglers) {
            List<Person> bestGroup = null;
            int bestAvg = -1;
            for (List<Person> g : groups) {
                if (g.size() >= MAX_GROUP_SIZE) continue;
                int avg = averageCompatibilityWithGroup(s, g);
                if (avg > bestAvg) {
                    bestAvg = avg;
                    bestGroup = g;
                }
            }
            if (bestGroup != null) {
                bestGroup.add(s);
            }
        }
    }
}
