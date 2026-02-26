package com.findyourpeople.auth;

import com.findyourpeople.model.Account;
import com.findyourpeople.io.AccountRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

//Global pool of all accounts. Loaded from disk on startup, saved on every add.
//Persists across app runs and can be accessed each time the code runs.

public class GlobalAccountPool {
    private final AccountRepository repository;
    private final List<Account> accounts;

    public GlobalAccountPool() {
        this.repository = new AccountRepository();
        this.accounts = new ArrayList<>(repository.load());
    }

    //Returns an unmodifiable view of all accounts in the pool.

    public List<Account> getAll() {
        return Collections.unmodifiableList(accounts);
    }

    //Adds a new account to the global pool and saves immediately to disk.

    public void add(Account account) {
        accounts.add(account);
        repository.save(accounts);
    }

    //Updates an existing account (e.g. lastMatchDate, paymentInfo) and saves.

    public void update(Account account) {
        accounts.removeIf(a -> a.getId().equals(account.getId()));
        accounts.add(account);
        repository.save(accounts);
    }

    //Finds an account by email.

    public Optional<Account> findByEmail(String email) {
        if (email == null) return Optional.empty();
        String normalized = email.trim().toLowerCase();
        return accounts.stream()
                .filter(a -> a.getEmail().equals(normalized))
                .findFirst();
    }

    //Returns true if an account with this email already exists.

    public boolean emailExists(String email) {
        return findByEmail(email).isPresent();
    }

    //Attempts sign-in. Returns the account if email and password match.

    public Optional<Account> signIn(String email, String password) {
        return findByEmail(email)
                .filter(a -> a.checkPassword(password));
    }

    //Number of accounts in the pool.

    public int size() {
        return accounts.size();
    }
}
