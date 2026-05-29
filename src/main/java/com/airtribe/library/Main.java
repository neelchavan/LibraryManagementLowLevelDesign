package com.airtribe.library;

import com.airtribe.library.entity.Book;
import com.airtribe.library.entity.Branch;
import com.airtribe.library.entity.Patron;
import com.airtribe.library.observer.LibraryObserver;
import com.airtribe.library.observer.NotificationObserver;
import com.airtribe.library.repository.BookRepository;
import com.airtribe.library.repository.PatronRepository;
import com.airtribe.library.service.BookService;
import com.airtribe.library.service.BranchService;
import com.airtribe.library.service.LendingService;
import com.airtribe.library.service.PatronService;
import com.airtribe.library.service.RecommendationService;
import com.airtribe.library.strategy.SearchByAuthor;
import com.airtribe.library.strategy.SearchByISBN;
import com.airtribe.library.strategy.SearchByTitle;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Create repositories
        BookRepository bookRepository = new BookRepository();
        PatronRepository patronRepository = new PatronRepository();

        // 2. Create observers list with one NotificationObserver
        List<LibraryObserver> observers = new ArrayList<>();
        observers.add(new NotificationObserver());

        // 3. Create services (inject dependencies)
        BookService bookService = new BookService(bookRepository, observers);
        PatronService patronService = new PatronService(patronRepository);
        LendingService lendingService = new LendingService(bookRepository, patronRepository, observers);
        BranchService branchService = new BranchService();
        RecommendationService recommendationService = new RecommendationService(patronRepository, bookRepository);

        System.out.println("========== LIBRARY MANAGEMENT SYSTEM ==========\n");

        // ===== PHASE 6 DEMO =====
        System.out.println("========== PHASE 6: ENTRY POINT DEMO ==========\n");

        // a. Add 5 books
        System.out.println("--- Adding Books ---");
        Book book1 = new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925);
        Book book2 = new Book("ISBN002", "To Kill a Mockingbird", "Harper Lee", 1960);
        Book book3 = new Book("ISBN003", "1984", "George Orwell", 1949);
        Book book4 = new Book("ISBN004", "Pride and Prejudice", "Jane Austen", 1813);
        Book book5 = new Book("ISBN005", "The Catcher in the Rye", "J.D. Salinger", 1951);

        bookService.addBook(book1);
        bookService.addBook(book2);
        bookService.addBook(book3);
        bookService.addBook(book4);
        bookService.addBook(book5);
        System.out.println();

        // b. Register 2 patrons
        System.out.println("--- Registering Patrons ---");
        Patron patron1 = patronService.registerPatron("John Doe", "john@example.com");
        Patron patron2 = patronService.registerPatron("Jane Smith", "jane@example.com");
        Patron patron3 = patronService.registerPatron("Alice Johnson", "alice@example.com");
        System.out.println();

        // c. Checkout 2 books
        System.out.println("--- Checking Out Books ---");
        lendingService.checkoutBook("ISBN001", patron1.getPatronId());
        lendingService.checkoutBook("ISBN002", patron2.getPatronId());
        System.out.println();

        // d. Search by title, author, and ISBN
        System.out.println("--- Searching Books ---");
        System.out.println("Search by Title (Gatsby):");
        bookService.search(new SearchByTitle(), "Gatsby").forEach(b -> System.out.println("  " + b));
        System.out.println();

        System.out.println("Search by Author (Orwell):");
        bookService.search(new SearchByAuthor(), "Orwell").forEach(b -> System.out.println("  " + b));
        System.out.println();

        System.out.println("Search by ISBN (ISBN003):");
        bookService.search(new SearchByISBN(), "ISBN003").forEach(b -> System.out.println("  " + b));
        System.out.println();

        // e. Return 1 book
        System.out.println("--- Returning Book ---");
        lendingService.returnBook("ISBN001");
        System.out.println();

        // f. Print active lendings and available inventory
        System.out.println("--- Active Lendings ---");
        lendingService.getActiveLendings().forEach(record ->
                System.out.println("  " + record.getBook().getTitle() + " - Patron: " + record.getPatron().getName())
        );
        System.out.println();

        System.out.println("--- Available Books ---");
        lendingService.getAvailableBooks().forEach(book ->
                System.out.println("  " + book.getTitle() + " (" + book.getIsbn() + ")")
        );
        System.out.println();

        System.out.println("--- Borrowed Books ---");
        lendingService.getBorrowedBooks().forEach(book ->
                System.out.println("  " + book.getTitle() + " (" + book.getIsbn() + ")")
        );
        System.out.println();

        // ===== PHASE 7 DEMO: RESERVATIONS =====
        System.out.println("========== PHASE 7.1: RESERVATION SYSTEM DEMO ==========\n");

        System.out.println("--- Attempting to reserve an unavailable book ---");
        try {
            lendingService.reserveBook("ISBN002", patron3.getPatronId());
            System.out.println("Reservation successful!");
        } catch (Exception e) {
            System.out.println("Reservation failed: " + e.getMessage());
        }
        System.out.println();

        System.out.println("--- Current Reservations ---");
        lendingService.getReservations().forEach((isbn, queue) ->
                System.out.println("  ISBN " + isbn + ": " + queue.size() + " patron(s) waiting")
        );
        System.out.println();

        System.out.println("--- Returning reserved book ---");
        lendingService.returnBook("ISBN002");
        System.out.println();

        // ===== PHASE 7.2 DEMO: MULTI-BRANCH SUPPORT =====
        System.out.println("========== PHASE 7.2: MULTI-BRANCH SUPPORT DEMO ==========\n");

        System.out.println("--- Creating Branches ---");
        Branch branch1 = new Branch("Main Branch", "Downtown");
        Branch branch2 = new Branch("North Branch", "Uptown");

        branchService.addBranch(branch1);
        branchService.addBranch(branch2);
        System.out.println();

        System.out.println("--- Adding Books to Branch 1 ---");
        branch1.getBranchInventory().save(book3);
        branch1.getBranchInventory().save(book4);
        System.out.println("  Branch 1 now has " + branch1.getBranchInventory().findAll().size() + " books");
        System.out.println();

        System.out.println("--- Transferring book from Branch 1 to Branch 2 ---");
        try {
            branchService.transferBook("ISBN003", branch1.getBranchId(), branch2.getBranchId());
            System.out.println("  Transfer successful!");
            System.out.println("  Branch 1 now has " + branch1.getBranchInventory().findAll().size() + " books");
            System.out.println("  Branch 2 now has " + branch2.getBranchInventory().findAll().size() + " books");
        } catch (Exception e) {
            System.out.println("  Transfer failed: " + e.getMessage());
        }
        System.out.println();

        // ===== PHASE 7.3 DEMO: RECOMMENDATION SYSTEM =====
        System.out.println("========== PHASE 7.3: RECOMMENDATION SYSTEM DEMO ==========\n");

        // Add more books by same authors
        Book book6 = new Book("ISBN006", "The Beautiful and Damned", "F. Scott Fitzgerald", 1922);
        Book book7 = new Book("ISBN007", "Animal Farm", "George Orwell", 1945);
        bookService.addBook(book6);
        bookService.addBook(book7);
        System.out.println();

        // Patron 1 has already borrowed ISBN001 by Fitzgerald
        System.out.println("--- Generating Recommendations for Patron 1 (read: The Great Gatsby) ---");
        List<Book> recommendations1 = recommendationService.recommend(patron1.getPatronId(), 3);
        if (recommendations1.isEmpty()) {
            System.out.println("  No recommendations available.");
        } else {
            recommendations1.forEach(book ->
                    System.out.println("  - " + book.getTitle() + " by " + book.getAuthor())
            );
        }
        System.out.println();

        // Patron 2 has already borrowed ISBN002 by Lee
        System.out.println("--- Generating Recommendations for Patron 2 (read: To Kill a Mockingbird) ---");
        List<Book> recommendations2 = recommendationService.recommend(patron2.getPatronId(), 3);
        if (recommendations2.isEmpty()) {
            System.out.println("  No recommendations available.");
        } else {
            recommendations2.forEach(book ->
                    System.out.println("  - " + book.getTitle() + " by " + book.getAuthor())
            );
        }
        System.out.println();

        System.out.println("========== END OF DEMO ==========");
    }
}
