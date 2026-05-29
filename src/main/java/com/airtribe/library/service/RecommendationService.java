package com.airtribe.library.service;

import com.airtribe.library.entity.Book;
import com.airtribe.library.entity.LendingRecord;
import com.airtribe.library.entity.Patron;
import com.airtribe.library.exception.PatronNotFoundException;
import com.airtribe.library.repository.BookRepository;
import com.airtribe.library.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RecommendationService {
    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);
    private PatronRepository patronRepository;
    private BookRepository bookRepository;

    public RecommendationService(PatronRepository patronRepository, BookRepository bookRepository) {
        this.patronRepository = patronRepository;
        this.bookRepository = bookRepository;
    }

    public List<Book> recommend(String patronId, int limit) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron with ID " + patronId + " not found"));

        // Get patron's borrowing history and extract authors
        List<LendingRecord> history = patron.getBorrowingHistory();
        Set<String> authorSet = new HashSet<>();
        Set<String> borrowedIsbnSet = new HashSet<>();

        for (LendingRecord record : history) {
            authorSet.add(record.getBook().getAuthor());
            borrowedIsbnSet.add(record.getBook().getIsbn());
        }

        // Find all available books by those authors not already borrowed
        List<Book> recommendations = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (authorSet.contains(book.getAuthor()) && !borrowedIsbnSet.contains(book.getIsbn())) {
                recommendations.add(book);
                if (recommendations.size() >= limit) {
                    break;
                }
            }
        }

        // If fewer than limit found, pad with most recently added books
        if (recommendations.size() < limit) {
            for (Book book : bookRepository.findAll()) {
                if (!recommendations.contains(book) && !borrowedIsbnSet.contains(book.getIsbn())) {
                    recommendations.add(book);
                    if (recommendations.size() >= limit) {
                        break;
                    }
                }
            }
        }

        logger.info("Generated {} recommendations for patron {}", recommendations.size(), patronId);
        return recommendations.subList(0, Math.min(recommendations.size(), limit));
    }
}

