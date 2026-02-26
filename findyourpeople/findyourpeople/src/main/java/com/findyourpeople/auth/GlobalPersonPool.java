package com.findyourpeople.auth;

import com.findyourpeople.model.Person;
import com.findyourpeople.io.PersonRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

//Global pool of all people (survey data). Loaded on startup, saved on add/update.

public class GlobalPersonPool {
    private final PersonRepository repository;
    private final List<Person> people;

    public GlobalPersonPool() {
        this.repository = new PersonRepository();
        this.people = new ArrayList<>(repository.load());
    }

    public List<Person> getAll() {
        return Collections.unmodifiableList(people);
    }

    public void add(Person person) {
        people.add(person);
        repository.save(people);
    }

    public void update(Person updated) {
        people.removeIf(p -> p.getId().equals(updated.getId()));
        people.add(updated);
        repository.save(people);
    }

    public Optional<Person> findByAccountId(String accountId) {
        if (accountId == null) return Optional.empty();
        return people.stream()
                .filter(p -> accountId.equals(p.getAccountId()))
                .findFirst();
    }

    public int size() {
        return people.size();
    }
}
