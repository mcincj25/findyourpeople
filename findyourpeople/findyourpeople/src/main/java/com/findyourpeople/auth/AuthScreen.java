package com.findyourpeople.auth;

import com.findyourpeople.model.Account;

import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

/**
 * Handles the initial create-account / sign-in screen and flow.
 * Uses GlobalAccountPool so all accounts persist and are available on every run.
 */
public class AuthScreen {
    private final Scanner scanner;
    private final GlobalAccountPool accountPool;

    public AuthScreen(Scanner scanner) {
        this.scanner = scanner;
        this.accountPool = new GlobalAccountPool();
    }

    /**
     * Shows the welcome screen and returns AuthResult (account + whether newly created).
     */
    public Optional<AuthResult> run() {
        while (true) {
            printWelcomeScreen();

            String choice = prompt("\nEnter your choice (1 or 2): ").trim();

            if ("1".equals(choice)) {
                Optional<AuthResult> result = createAccount();
                if (result.isPresent()) {
                    if (result.get().isNewAccount()) {
                        accountPool.add(result.get().account());
                        System.out.println("\n✓ Account created! Welcome, " + result.get().account().getName() + ".");
                    } else {
                        System.out.println("\n✓ Welcome back, " + result.get().account().getName() + "!");
                    }
                    return result;
                }
            } else if ("2".equals(choice)) {
                if (accountPool.size() == 0) {
                    System.out.println("\nNo accounts exist yet. Please create an account first.");
                    continue;
                }
                Optional<Account> signedIn = signIn();
                if (signedIn.isPresent()) {
                    System.out.println("\n✓ Welcome back, " + signedIn.get().getName() + "!");
                    return Optional.of(new AuthResult(signedIn.get(), false));
                }
                System.out.println("\nEmail or password incorrect. Please try again.");
            } else {
                System.out.println("\nInvalid choice. Please enter 1 or 2.");
            }
        }
    }

    private void printWelcomeScreen() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("        FindYourPeople");
        System.out.println("   Match with students like you");
        System.out.println("=".repeat(50));
        System.out.println();
        System.out.println("  1) Create an account");
        System.out.println("  2) Sign in");
        System.out.println();
    }

    private Optional<AuthResult> createAccount() {
        System.out.println("\n--- Create Account ---");
        System.out.println("Let's get you set up. (Press Enter to skip optional fields.)\n");

        String name = promptRequired("Full name: ");
        if (name == null) return Optional.empty();

        String email;
        while (true) {
            String input = promptRequired("Email: ");
            if (input == null) return Optional.empty();
            email = input.trim().toLowerCase();
            if (email.contains("@") && email.contains(".")) {
                if (accountPool.emailExists(email)) {
                    System.out.println("That email is already registered.");
                    System.out.print("Type 'sign in' to sign in, or press Enter to try a different email: ");
                    String action = scanner.nextLine().trim();
                    if ("sign in".equalsIgnoreCase(action)) {
                        Optional<Account> signedIn = signIn();
                        return signedIn.map(a -> new AuthResult(a, false));
                    }
                } else {
                    break;
                }
            } else {
                System.out.println("Please enter a valid email address.");
            }
        }

        String password;
        while (true) {
            password = promptRequired("Password (min 4 characters): ");
            if (password == null) return Optional.empty();
            if (password.length() >= 4) break;
            System.out.println("Password must be at least 4 characters.");
        }

        String university = prompt("University or school (optional): ").trim();

        String id = UUID.randomUUID().toString();
        return Optional.of(new AuthResult(new Account(id, name, email, password, university), true));
    }

    private Optional<Account> signIn() {
        System.out.println("\n--- Sign In ---\n");

        String email = prompt("Email: ").trim().toLowerCase();
        if (email.isEmpty()) return Optional.empty();

        String password = prompt("Password: ");
        if (password == null) return Optional.empty();

        return accountPool.signIn(email, password);
    }

    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private String promptRequired(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();
            if (value == null) return null;
            value = value.trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field is required.");
        }
    }
}
