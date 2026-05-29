package com.airtribe.library.service;

import com.airtribe.library.entity.Patron;
import com.airtribe.library.entity.LendingRecord;
import com.airtribe.library.exception.PatronNotFoundException;
import com.airtribe.library.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class PatronService {
    private static final Logger logger = LoggerFactory.getLogger(PatronService.class);
    private PatronRepository patronRepository;

    public PatronService(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
    }

    public Patron registerPatron(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patron name cannot be blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Patron email cannot be blank");
        }

        Patron patron = new Patron(name, email);
        patronRepository.save(patron);
        logger.info("Patron registered: {}", patron.getPatronId());
        return patron;
    }

    public void updatePatron(String patronId, String newName, String newEmail) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron with ID " + patronId + " not found"));

        patron.setName(newName);
        patron.setEmail(newEmail);
        patronRepository.save(patron);
        logger.info("Patron updated: {}", patronId);
    }

    public Optional<Patron> findById(String patronId) {
        return patronRepository.findById(patronId);
    }

    public List<LendingRecord> getBorrowingHistory(String patronId) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron with ID " + patronId + " not found"));
        return patron.getBorrowingHistory();
    }
}

