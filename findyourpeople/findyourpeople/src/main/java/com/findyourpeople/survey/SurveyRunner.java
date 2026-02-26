package com.findyourpeople.survey;

import com.findyourpeople.model.Person;
import com.findyourpeople.model.Question;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

//Prompts for survey input and collects answers via CLI.

public class SurveyRunner {
    private final Scanner scanner;

    public SurveyRunner(Scanner scanner) {
        this.scanner = scanner;
    }

    public Person run(Survey survey, String defaultName) {
        return run(survey, defaultName, null);
    }


    public Person run(Survey survey, String defaultName, String accountId) {
        String name;
        if (defaultName != null && !defaultName.trim().isEmpty()) {
            name = defaultName.trim();
        } else {
            System.out.println("\n--- New Participant ---");
            System.out.print("Enter your name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Anonymous";
        }

        Map<String, String> answers = new HashMap<>();
        for (Question q : survey.getQuestions()) {
            String value = promptQuestion(q);
            answers.put(q.getId(), value);
        }

        String id = UUID.randomUUID().toString();
        return new Person(id, name, answers, accountId);
    }

    //Runs survey in edit mode. Pre-fills with current answers; user can change each.
     //Returns updated Person with new answers.

    public Person runForEdit(Survey survey, Person existing) {
        Map<String, String> answers = new HashMap<>();
        for (Question q : survey.getQuestions()) {
            String current = existing.getAnswer(q.getId());
            String value = promptQuestionForEdit(q, current);
            answers.put(q.getId(), value != null && !value.isEmpty() ? value : (current != null ? current : ""));
        }
        return existing.withAnswers(answers);
    }

    private String promptQuestionForEdit(Question q, String currentValue) {
        System.out.println("\n" + q.getText());
        if (currentValue != null && !currentValue.isEmpty()) {
            System.out.println("  (current: " + formatOption(currentValue) + ")");
        }
        String[] options = q.getOptions();
        if (options != null && options.length > 0) {
            for (int i = 0; i < options.length; i++) {
                System.out.println("  " + (i + 1) + ") " + formatOption(options[i]));
            }
            System.out.print("Enter number to change, or press Enter to keep current: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return currentValue;
            try {
                int idx = Integer.parseInt(line);
                if (idx >= 1 && idx <= options.length) return options[idx - 1];
            } catch (NumberFormatException ignored) {}
            return currentValue;
        }
        System.out.print("New value (or Enter to keep): ");
        String line = scanner.nextLine().trim();
        return line.isEmpty() && currentValue != null ? currentValue : line;
    }

    private String promptQuestion(Question q) {
        System.out.println("\n" + q.getText());
        String[] options = q.getOptions();
        if (options != null && options.length > 0) {
            for (int i = 0; i < options.length; i++) {
                System.out.println("  " + (i + 1) + ") " + formatOption(options[i]));
            }
            System.out.print("Enter number (1-" + options.length + "): ");
            String line = scanner.nextLine().trim();
            try {
                int idx = Integer.parseInt(line);
                if (idx >= 1 && idx <= options.length) {
                    return options[idx - 1];
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid input, defaulting to first option.");
            return options[0];
        }

        System.out.print("Your answer: ");
        return scanner.nextLine().trim();
    }

    private String formatOption(String opt) {
        return opt.replace('_', ' ');
    }
}
