package com.findyourpeople.model;

import java.time.LocalDate;

//Represents a user account. Matching uses survey (Person) data.

public class Account {
    private final String id;
    private final String name;
    private final String email;
    private final String password;
    private final String university;
    private final LocalDate lastMatchDate;
    private final PaymentInfo paymentInfo;

    public Account(String id, String name, String email, String password, String university) {
        this(id, name, email, password, university, null, PaymentInfo.empty());
    }

    public Account(String id, String name, String email, String password, String university,
                   LocalDate lastMatchDate, PaymentInfo paymentInfo) {
        this.id = id;
        this.name = name;
        this.email = email != null ? email.trim().toLowerCase() : "";
        this.password = password != null ? password : "";
        this.university = university != null ? university.trim() : "";
        this.lastMatchDate = lastMatchDate;
        this.paymentInfo = paymentInfo != null ? paymentInfo : PaymentInfo.empty();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getUniversity() { return university; }
    public LocalDate getLastMatchDate() { return lastMatchDate; }
    public PaymentInfo getPaymentInfo() { return paymentInfo; }

    public boolean checkPassword(String input) {
        return input != null && input.equals(password);
    }

    public Account withLastMatchDate(LocalDate date) {
        return new Account(id, name, email, password, university, date, paymentInfo);
    }

    public Account withPaymentInfo(PaymentInfo info) {
        return new Account(id, name, email, password, university, lastMatchDate, info);
    }
}
