package com.airtribe.library.repository;

import com.airtribe.library.entity.Book;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookRepository {
    private Map<String, Book> books;

    public BookRepository() {
        this.books = new HashMap<>();
    }

    public void save(Book book) {
        books.put(book.getIsbn(), book);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> findAll() {
        return List.copyOf(books.values());
    }

    public void delete(String isbn) {
        books.remove(isbn);
    }

    public boolean exists(String isbn) {
        return books.containsKey(isbn);
    }
}

