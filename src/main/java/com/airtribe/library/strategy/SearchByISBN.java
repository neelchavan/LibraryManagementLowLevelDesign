package com.airtribe.library.strategy;

import com.airtribe.library.entity.Book;

import java.util.List;

public class SearchByISBN implements SearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        return books.stream()
                .filter(book -> book.getIsbn().equalsIgnoreCase(query))
                .toList();
    }
}

