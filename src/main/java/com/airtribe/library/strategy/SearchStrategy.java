package com.airtribe.library.strategy;

import com.airtribe.library.entity.Book;

import java.util.List;

public interface SearchStrategy {
    List<Book> search(List<Book> books, String query);
}

