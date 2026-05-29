package com.airtribe.library.entity;

import com.airtribe.library.repository.BookRepository;

import java.util.UUID;

public class Branch {
    private final String branchId;
    private String name;
    private String location;
    private BookRepository branchInventory;

    public Branch(String name, String location) {
        this.branchId = UUID.randomUUID().toString();
        this.name = name;
        this.location = location;
        this.branchInventory = new BookRepository();
    }

    public String getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BookRepository getBranchInventory() {
        return branchInventory;
    }

    @Override
    public String toString() {
        return "Branch{" +
                "branchId='" + branchId + '\'' +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                '}';
    }
}

