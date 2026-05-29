package com.airtribe.library.repository;

import com.airtribe.library.entity.Patron;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PatronRepository {
    private Map<String, Patron> patrons;

    public PatronRepository() {
        this.patrons = new HashMap<>();
    }

    public void save(Patron patron) {
        patrons.put(patron.getPatronId(), patron);
    }

    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(patrons.get(patronId));
    }

    public List<Patron> findAll() {
        return List.copyOf(patrons.values());
    }

    public void delete(String patronId) {
        patrons.remove(patronId);
    }
}

