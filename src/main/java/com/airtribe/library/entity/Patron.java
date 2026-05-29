package com.airtribe.library.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Patron {
    private final String patronId;
    private String name;
    private String email;
    private List<LendingRecord> borrowingHistory;

    public Patron(String name, String email) {
        this.patronId = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.borrowingHistory = new ArrayList<>();
    }

    public String getPatronId() {
        return patronId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<LendingRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    public void addToHistory(LendingRecord record) {
        borrowingHistory.add(record);
    }

    @Override
    public String toString() {
        return "Patron{" +
                "patronId='" + patronId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", borrowingHistory=" + borrowingHistory +
                '}';
    }
}

