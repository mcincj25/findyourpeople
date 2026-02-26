package com.findyourpeople;

import com.findyourpeople.auth.AuthResult;
import com.findyourpeople.auth.AuthScreen;
import com.findyourpeople.auth.GlobalAccountPool;
import com.findyourpeople.auth.GlobalPersonPool;
import com.findyourpeople.matching.ActivitySuggester;
import com.findyourpeople.matching.CompatibilityScorer;
import com.findyourpeople.matching.GroupFormer;
import com.findyourpeople.model.Account;
import com.findyourpeople.model.PaymentInfo;
import com.findyourpeople.model.Person;
import com.findyourpeople.survey.Survey;
import com.findyourpeople.survey.SurveyRunner;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * FindYourPeople. Flow: Create account → survey → main menu.
 * Account + survey data in global pool. Find matches once per day; payment for more.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GlobalAccountPool accountPool = new GlobalAccountPool();
        GlobalPersonPool personPool = new GlobalPersonPool();

        AuthScreen authScreen = new AuthScreen(scanner);
        Optional<AuthResult> authResult = authScreen.run();
        if (authResult.isEmpty()) {
            System.out.println("Goodbye!");
            return;
        }

        AuthResult result = authResult.get();
        Account account = result.account();
        Survey survey = Survey.createDefaultSurvey();
        SurveyRunner runner = new SurveyRunner(scanner);

        if (result.isNewAccount()) {
            System.out.println("\nLet's learn a bit about you so we can find your people.");
            Person p = runner.run(survey, account.getName(), account.getId());
            personPool.add(p);
            System.out.println("\n✓ All set! Here's your main menu.");
        }

        runMainMenu(scanner, account, accountPool, personPool, survey, runner);
    }

    private static void runMainMenu(Scanner scanner, Account account, GlobalAccountPool accountPool,
                                    GlobalPersonPool personPool, Survey survey, SurveyRunner runner) {
        while (true) {
            account = accountPool.findByEmail(account.getEmail()).orElse(account);
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> editSurvey(account, personPool, survey, runner);
                case "2" -> runFindMatches(scanner, account, accountPool, personPool, survey);
                case "3" -> viewAccount(account);
                case "4" -> {
                    System.out.println("\nSigned out. Goodbye!");
                    return;
                }
                default -> System.out.println("\nInvalid choice. Enter 1–4.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n" + "-".repeat(40));
        System.out.println("  Main Menu");
        System.out.println("-".repeat(40));
        System.out.println("  1) edit survey");
        System.out.println("  2) find matches");
        System.out.println("  3) view account");
        System.out.println("  4) sign out");
        System.out.println("-".repeat(40));
        System.out.print("\nChoice (1–4): ");
    }

    private static void editSurvey(Account account, GlobalPersonPool personPool, Survey survey, SurveyRunner runner) {
        Optional<Person> me = personPool.findByAccountId(account.getId());
        if (me.isEmpty()) {
            System.out.println("\nLet's learn a bit about you.");
            Person p = runner.run(survey, account.getName(), account.getId());
            personPool.add(p);
            System.out.println("\n✓ Survey complete. Your preferences are saved.");
            return;
        }
        System.out.println("\n--- Edit Your Preferences ---");
        Person updated = runner.runForEdit(survey, me.get());
        personPool.update(updated);
        System.out.println("\n✓ Preferences updated. Your matches will reflect these changes.");
    }

    private static void runFindMatches(Scanner scanner, Account account, GlobalAccountPool accountPool,
                                       GlobalPersonPool personPool, Survey survey) {
        LocalDate today = LocalDate.now();
        if (today.equals(account.getLastMatchDate())) {
            showPaymentScreen(scanner, account, accountPool, personPool, survey);
            return;
        }

        List<Person> people = personPool.getAll();
        if (people.size() < 3) {
            System.out.println("\nNot enough people in the pool yet. Need at least 3. Invite friends!");
            return;
        }

        CompatibilityScorer scorer = new CompatibilityScorer(survey);
        GroupFormer former = new GroupFormer(scorer);
        ActivitySuggester suggester = new ActivitySuggester(survey);
        List<List<Person>> groups = former.formGroups(people);

        System.out.println("\n" + "=".repeat(50));
        System.out.println("  Matched Groups");
        System.out.println("=".repeat(50));
        for (int i = 0; i < groups.size(); i++) {
            List<Person> group = groups.get(i);
            String names = group.stream()
                    .map(Person::getName)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            System.out.println("\n  Group " + (i + 1) + ": " + names);
            System.out.println("  Suggested activity: " + suggester.suggest(group));
        }
        System.out.println();

        Account updated = account.withLastMatchDate(today);
        accountPool.update(updated);
    }

    private static void showPaymentScreen(Scanner sc, Account account, GlobalAccountPool accountPool,
                                          GlobalPersonPool personPool, Survey survey) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("  Additional Match (Once Per Day Limit)");
        System.out.println("=".repeat(50));
        System.out.println("  You've already found matches today.");
        System.out.println("  Enter payment details to run another match session.");
        System.out.println("=".repeat(50));

        boolean paymentOk = false;
        if (account.getPaymentInfo() != null && account.getPaymentInfo().isSaved()) {
            System.out.println("\n  Payment on file: ****" + account.getPaymentInfo().getCardLast4());
            System.out.print("  Use saved payment? (y/n): ");
            if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
                paymentOk = true;
            }
        }

        if (!paymentOk) {
            System.out.print("\n  Card number (last 4 digits for demo): ");
            String last4 = sc.nextLine().trim();
            if (last4.length() > 4) last4 = last4.substring(last4.length() - 4);
            System.out.print("  Expiry month (MM): ");
            String month = sc.nextLine().trim();
            System.out.print("  Expiry year (YY): ");
            String year = sc.nextLine().trim();
            System.out.print("  Save payment for future? (y/n): ");
            boolean save = "y".equalsIgnoreCase(sc.nextLine().trim());
            PaymentInfo pi = new PaymentInfo(last4, month, year, save);
            Account withPayment = account.withPaymentInfo(pi);
            accountPool.update(withPayment);
            account = withPayment;
        }

        System.out.println("\n✓ Payment processed. Running matches...\n");
        List<Person> people = personPool.getAll();
        if (people.size() >= 3) {
            CompatibilityScorer scorer = new CompatibilityScorer(survey);
            GroupFormer former = new GroupFormer(scorer);
            ActivitySuggester suggester = new ActivitySuggester(survey);
            List<List<Person>> groups = former.formGroups(people);
            System.out.println("  Matched Groups");
            System.out.println("-".repeat(50));
            for (int i = 0; i < groups.size(); i++) {
                List<Person> group = groups.get(i);
                String names = group.stream().map(Person::getName).reduce((a, b) -> a + ", " + b).orElse("");
                System.out.println("  Group " + (i + 1) + ": " + names);
                System.out.println("  Suggested: " + suggester.suggest(group));
            }
        }
    }

    private static void viewAccount(Account account) {
        System.out.println("\n--- Your Account ---");
        System.out.println("  Name: " + account.getName());
        System.out.println("  Email: " + account.getEmail());
        if (account.getUniversity() != null && !account.getUniversity().isEmpty()) {
            System.out.println("  University: " + account.getUniversity());
        }
        if (account.getPaymentInfo() != null && account.getPaymentInfo().isSaved()) {
            System.out.println("  Payment: ****" + account.getPaymentInfo().getCardLast4() + " (saved)");
        }
        System.out.println();
    }
}
