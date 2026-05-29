package com.airtribe.library.service;

import com.airtribe.library.entity.Book;
import com.airtribe.library.entity.LendingRecord;
import com.airtribe.library.entity.Patron;
import com.airtribe.library.enums.BookStatus;
import com.airtribe.library.enums.LendingStatus;
import com.airtribe.library.exception.BookNotFoundException;
import com.airtribe.library.exception.BookNotAvailableException;
import com.airtribe.library.exception.PatronNotFoundException;
import com.airtribe.library.observer.LibraryEvent;
import com.airtribe.library.observer.LibraryObserver;
import com.airtribe.library.repository.BookRepository;
import com.airtribe.library.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class LendingService {
    private static final Logger logger = LoggerFactory.getLogger(LendingService.class);
    private BookRepository bookRepository;
    private PatronRepository patronRepository;
    private List<LibraryObserver> observers;
    private List<LendingRecord> activeLendings;
    private Map<String, Queue<String>> reservations;  // isbn -> queue of patronIds

    public LendingService(BookRepository bookRepository, PatronRepository patronRepository, List<LibraryObserver> observers) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.observers = observers;
        this.activeLendings = new ArrayList<>();
        this.reservations = new HashMap<>();
    }

    public LendingRecord checkoutBook(String isbn, String patronId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));

        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron with ID " + patronId + " not found"));

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new BookNotAvailableException("Book with ISBN " + isbn + " is not available");
        }

        book.setStatus(BookStatus.BORROWED);
        LendingRecord record = new LendingRecord(book, patron);
        activeLendings.add(record);
        patron.addToHistory(record);
        bookRepository.save(book);

        notifyObservers(LibraryEvent.BOOK_CHECKED_OUT, isbn + " by patron " + patronId);
        logger.info("Book checked out: {} by patron {}", isbn, patronId);

        return record;
    }

    public LendingRecord returnBook(String isbn) {
        LendingRecord record = activeLendings.stream()
                .filter(r -> r.getBook().getIsbn().equals(isbn) && r.getStatus() == LendingStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active lending found for ISBN " + isbn));

        record.markReturned();
        Book book = record.getBook();
        book.setStatus(BookStatus.AVAILABLE);
        bookRepository.save(book);

        notifyObservers(LibraryEvent.BOOK_RETURNED, isbn);
        logger.info("Book returned: {}", isbn);

        // Check if there are reservations for this book
        Queue<String> reservationQueue = reservations.get(isbn);
        if (reservationQueue != null && !reservationQueue.isEmpty()) {
            String nextPatronId = reservationQueue.poll();
            notifyObservers(LibraryEvent.BOOK_AVAILABLE, "Reserved book " + isbn + " is now available for patron " + nextPatronId);
            logger.info("Reserved book {} is now available for patron {}", isbn, nextPatronId);
        }

        return record;
    }

    public List<LendingRecord> getActiveLendings() {
        List<LendingRecord> active = activeLendings.stream()
                .filter(r -> r.getStatus() == LendingStatus.ACTIVE)
                .toList();
        return Collections.unmodifiableList(active);
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findAll().stream()
                .filter(book -> book.getStatus() == BookStatus.AVAILABLE)
                .toList();
    }

    public List<Book> getBorrowedBooks() {
        return bookRepository.findAll().stream()
                .filter(book -> book.getStatus() == BookStatus.BORROWED)
                .toList();
    }

    public void reserveBook(String isbn, String patronId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));

        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron with ID " + patronId + " not found"));

        if (book.getStatus() == BookStatus.AVAILABLE) {
            throw new IllegalStateException("Book with ISBN " + isbn + " is available. Patron should check it out instead.");
        }

        book.setStatus(BookStatus.RESERVED);
        bookRepository.save(book);

        reservations.computeIfAbsent(isbn, k -> new LinkedList<>()).add(patronId);
        notifyObservers(LibraryEvent.BOOK_RESERVED, isbn + " reserved by patron " + patronId);
        logger.info("Book {} reserved by patron {}", isbn, patronId);
    }

    public Map<String, Queue<String>> getReservations() {
        return Collections.unmodifiableMap(reservations);
    }

    private void notifyObservers(LibraryEvent event, Object payload) {
        for (LibraryObserver observer : observers) {
            observer.onEvent(event, payload);
        }
    }
}

