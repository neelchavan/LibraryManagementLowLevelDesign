package com.airtribe.library.service;

import com.airtribe.library.entity.Book;
import com.airtribe.library.exception.BookNotFoundException;
import com.airtribe.library.observer.LibraryObserver;
import com.airtribe.library.repository.BookRepository;
import com.airtribe.library.strategy.SearchStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    private BookRepository bookRepository;
    private List<LibraryObserver> observers;

    public BookService(BookRepository bookRepository, List<LibraryObserver> observers) {
        this.bookRepository = bookRepository;
        this.observers = observers;
    }

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new IllegalArgumentException("Book ISBN cannot be blank");
        }
        bookRepository.save(book);
        logger.info("Book added: {}", book.getIsbn());
    }

    public void removeBook(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));

        if (book.getStatus().toString().equals("BORROWED")) {
            throw new IllegalStateException("Cannot remove a borrowed book");
        }

        bookRepository.delete(isbn);
        logger.info("Book removed: {}", isbn);
    }

    public void updateBook(Book updatedBook) {
        Book existingBook = bookRepository.findByIsbn(updatedBook.getIsbn())
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + updatedBook.getIsbn() + " not found"));

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setPublicationYear(updatedBook.getPublicationYear());

        bookRepository.save(existingBook);
        logger.info("Book updated: {}", updatedBook.getIsbn());
    }

    public List<Book> search(SearchStrategy strategy, String query) {
        return strategy.search(bookRepository.findAll(), query);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }
}

