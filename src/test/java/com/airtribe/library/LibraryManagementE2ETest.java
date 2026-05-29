package com.airtribe.library;

import com.airtribe.library.entity.Book;
import com.airtribe.library.entity.LendingRecord;
import com.airtribe.library.entity.Patron;
import com.airtribe.library.enums.BookStatus;
import com.airtribe.library.enums.LendingStatus;
import com.airtribe.library.exception.BookNotAvailableException;
import com.airtribe.library.exception.BookNotFoundException;
import com.airtribe.library.exception.PatronNotFoundException;
import com.airtribe.library.observer.LibraryObserver;
import com.airtribe.library.repository.BookRepository;
import com.airtribe.library.repository.PatronRepository;
import com.airtribe.library.service.BookService;
import com.airtribe.library.service.LendingService;
import com.airtribe.library.service.PatronService;
import com.airtribe.library.strategy.SearchByAuthor;
import com.airtribe.library.strategy.SearchByISBN;
import com.airtribe.library.strategy.SearchByTitle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive E2E tests for Library Management System.
 * Covers critical workflows: book management, patron management, lending, and reservations.
 */
@DisplayName("Library Management System E2E Tests")
class LibraryManagementE2ETest {

    private BookRepository bookRepository;
    private PatronRepository patronRepository;
    private List<LibraryObserver> observers;
    private BookService bookService;
    private PatronService patronService;
    private LendingService lendingService;

    @BeforeEach
    void setUp() {
        bookRepository = new BookRepository();
        patronRepository = new PatronRepository();
        observers = new ArrayList<>();
        bookService = new BookService(bookRepository, observers);
        patronService = new PatronService(patronRepository);
        lendingService = new LendingService(bookRepository, patronRepository, observers);
    }

    // ===================== BOOK SERVICE TESTS =====================

    @Test
    @DisplayName("Should add a book successfully")
    void testAddBookSuccess() {
        Book book = new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925);
        bookService.addBook(book);

        Optional<Book> retrieved = bookService.findByIsbn("ISBN001");
        assertTrue(retrieved.isPresent());
        assertEquals("The Great Gatsby", retrieved.get().getTitle());
        assertEquals(BookStatus.AVAILABLE, retrieved.get().getStatus());
    }

    @Test
    @DisplayName("Should throw exception when adding null book")
    void testAddNullBook() {
        assertThrows(IllegalArgumentException.class, () -> bookService.addBook(null));
    }

    @Test
    @DisplayName("Should throw exception when adding book with blank ISBN")
    void testAddBookWithBlankISBN() {
        Book book = new Book("", "Title", "Author", 2020);
        assertThrows(IllegalArgumentException.class, () -> bookService.addBook(book));
    }

    @Test
    @DisplayName("Should update book successfully")
    void testUpdateBookSuccess() {
        Book book = new Book("ISBN001", "Original Title", "Original Author", 1925);
        bookService.addBook(book);

        Book updatedBook = new Book("ISBN001", "New Title", "New Author", 1926);
        bookService.updateBook(updatedBook);

        Optional<Book> retrieved = bookService.findByIsbn("ISBN001");
        assertTrue(retrieved.isPresent());
        assertEquals("New Title", retrieved.get().getTitle());
        assertEquals("New Author", retrieved.get().getAuthor());
        assertEquals(1926, retrieved.get().getPublicationYear());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent book")
    void testUpdateNonExistentBook() {
        Book book = new Book("ISBN999", "Title", "Author", 2020);
        assertThrows(BookNotFoundException.class, () -> bookService.updateBook(book));
    }

    @Test
    @DisplayName("Should remove available book successfully")
    void testRemoveAvailableBookSuccess() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        bookService.removeBook("ISBN001");

        Optional<Book> retrieved = bookService.findByIsbn("ISBN001");
        assertTrue(retrieved.isEmpty());
    }

    @Test
    @DisplayName("Should throw exception when removing borrowed book")
    void testRemoveBorrowedBookFails() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron = patronService.registerPatron("John Doe", "john@example.com");
        lendingService.checkoutBook("ISBN001", patron.getPatronId());

        assertThrows(IllegalStateException.class, () -> bookService.removeBook("ISBN001"));
    }

    @Test
    @DisplayName("Should throw exception when removing non-existent book")
    void testRemoveNonExistentBook() {
        assertThrows(BookNotFoundException.class, () -> bookService.removeBook("ISBN999"));
    }

    // ===================== SEARCH STRATEGY TESTS =====================

    @Test
    @DisplayName("Should search books by title successfully")
    void testSearchByTitleSuccess() {
        bookService.addBook(new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925));
        bookService.addBook(new Book("ISBN002", "To Kill a Mockingbird", "Harper Lee", 1960));
        bookService.addBook(new Book("ISBN003", "1984", "George Orwell", 1949));

        List<Book> results = bookService.search(new SearchByTitle(), "Gatsby");
        assertEquals(1, results.size());
        assertEquals("The Great Gatsby", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should search books by author successfully")
    void testSearchByAuthorSuccess() {
        bookService.addBook(new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925));
        bookService.addBook(new Book("ISBN002", "To Kill a Mockingbird", "Harper Lee", 1960));
        bookService.addBook(new Book("ISBN003", "1984", "George Orwell", 1949));

        List<Book> results = bookService.search(new SearchByAuthor(), "Orwell");
        assertEquals(1, results.size());
        assertEquals("1984", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should search books by ISBN successfully")
    void testSearchByISBNSuccess() {
        bookService.addBook(new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925));
        bookService.addBook(new Book("ISBN002", "To Kill a Mockingbird", "Harper Lee", 1960));

        List<Book> results = bookService.search(new SearchByISBN(), "ISBN001");
        assertEquals(1, results.size());
        assertEquals("ISBN001", results.get(0).getIsbn());
    }

    @Test
    @DisplayName("Should return empty list when search query not found")
    void testSearchNotFound() {
        bookService.addBook(new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925));

        List<Book> results = bookService.search(new SearchByTitle(), "NonExistent");
        assertTrue(results.isEmpty());
    }

    // ===================== PATRON SERVICE TESTS =====================

    @Test
    @DisplayName("Should register patron successfully")
    void testRegisterPatronSuccess() {
        Patron patron = patronService.registerPatron("John Doe", "john@example.com");

        assertNotNull(patron.getPatronId());
        assertEquals("John Doe", patron.getName());
        assertEquals("john@example.com", patron.getEmail());

        Optional<Patron> retrieved = patronService.findById(patron.getPatronId());
        assertTrue(retrieved.isPresent());
    }

    @Test
    @DisplayName("Should throw exception when registering patron with blank name")
    void testRegisterPatronWithBlankName() {
        assertThrows(IllegalArgumentException.class,
            () -> patronService.registerPatron("", "email@example.com"));
    }

    @Test
    @DisplayName("Should throw exception when registering patron with blank email")
    void testRegisterPatronWithBlankEmail() {
        assertThrows(IllegalArgumentException.class,
            () -> patronService.registerPatron("John Doe", ""));
    }

    @Test
    @DisplayName("Should update patron successfully")
    void testUpdatePatronSuccess() {
        Patron patron = patronService.registerPatron("John Doe", "john@example.com");
        String patronId = patron.getPatronId();

        patronService.updatePatron(patronId, "Jane Doe", "jane@example.com");

        Optional<Patron> updated = patronService.findById(patronId);
        assertTrue(updated.isPresent());
        assertEquals("Jane Doe", updated.get().getName());
        assertEquals("jane@example.com", updated.get().getEmail());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent patron")
    void testUpdateNonExistentPatron() {
        assertThrows(PatronNotFoundException.class,
            () -> patronService.updatePatron("INVALID_ID", "Name", "email@example.com"));
    }

    // ===================== LENDING SERVICE TESTS =====================

    @Test
    @DisplayName("Should checkout book successfully")
    void testCheckoutBookSuccess() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron = patronService.registerPatron("John Doe", "john@example.com");

        LendingRecord record = lendingService.checkoutBook("ISBN001", patron.getPatronId());

        assertNotNull(record.getRecordId());
        assertEquals("ISBN001", record.getBook().getIsbn());
        assertEquals(patron.getPatronId(), record.getPatron().getPatronId());
        assertEquals(LendingStatus.ACTIVE, record.getStatus());

        // Book status should be BORROWED
        Optional<Book> checkedOutBook = bookService.findByIsbn("ISBN001");
        assertEquals(BookStatus.BORROWED, checkedOutBook.get().getStatus());
    }

    @Test
    @DisplayName("Should throw exception when checking out non-existent book")
    void testCheckoutNonExistentBook() {
        Patron patron = patronService.registerPatron("John Doe", "john@example.com");

        assertThrows(BookNotFoundException.class,
            () -> lendingService.checkoutBook("ISBN999", patron.getPatronId()));
    }

    @Test
    @DisplayName("Should throw exception when checking out for non-existent patron")
    void testCheckoutForNonExistentPatron() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        assertThrows(PatronNotFoundException.class,
            () -> lendingService.checkoutBook("ISBN001", "INVALID_PATRON_ID"));
    }

    @Test
    @DisplayName("Should throw exception when checking out unavailable book")
    void testCheckoutUnavailableBook() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron1 = patronService.registerPatron("John Doe", "john@example.com");
        Patron patron2 = patronService.registerPatron("Jane Doe", "jane@example.com");

        // First patron checks out
        lendingService.checkoutBook("ISBN001", patron1.getPatronId());

        // Second patron tries to checkout same book
        assertThrows(BookNotAvailableException.class,
            () -> lendingService.checkoutBook("ISBN001", patron2.getPatronId()));
    }

    @Test
    @DisplayName("Should return book successfully")
    void testReturnBookSuccess() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron = patronService.registerPatron("John Doe", "john@example.com");
        LendingRecord lendRecord = lendingService.checkoutBook("ISBN001", patron.getPatronId());

        // Return the book
        LendingRecord returnedRecord = lendingService.returnBook("ISBN001");

        assertEquals(LendingStatus.RETURNED, returnedRecord.getStatus());
        assertNotNull(returnedRecord.getReturnDate());

        // Book status should be AVAILABLE again
        Optional<Book> returnedBook = bookService.findByIsbn("ISBN001");
        assertEquals(BookStatus.AVAILABLE, returnedBook.get().getStatus());
    }

    @Test
    @DisplayName("Should throw exception when returning book that was not checked out")
    void testReturnBookNotCheckedOut() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        assertThrows(IllegalStateException.class, () -> lendingService.returnBook("ISBN001"));
    }

    @Test
    @DisplayName("Should get active lendings correctly")
    void testGetActiveLendings() {
        bookService.addBook(new Book("ISBN001", "Book 1", "Author 1", 2020));
        bookService.addBook(new Book("ISBN002", "Book 2", "Author 2", 2020));
        bookService.addBook(new Book("ISBN003", "Book 3", "Author 3", 2020));

        Patron patron1 = patronService.registerPatron("Patron 1", "patron1@example.com");
        Patron patron2 = patronService.registerPatron("Patron 2", "patron2@example.com");

        lendingService.checkoutBook("ISBN001", patron1.getPatronId());
        lendingService.checkoutBook("ISBN002", patron2.getPatronId());
        lendingService.checkoutBook("ISBN003", patron1.getPatronId());

        List<LendingRecord> activeLendings = lendingService.getActiveLendings();
        assertEquals(3, activeLendings.size());

        // Return one book
        lendingService.returnBook("ISBN001");

        activeLendings = lendingService.getActiveLendings();
        assertEquals(2, activeLendings.size());
    }

    @Test
    @DisplayName("Should get available books correctly")
    void testGetAvailableBooks() {
        bookService.addBook(new Book("ISBN001", "Book 1", "Author 1", 2020));
        bookService.addBook(new Book("ISBN002", "Book 2", "Author 2", 2020));
        bookService.addBook(new Book("ISBN003", "Book 3", "Author 3", 2020));

        List<Book> available = lendingService.getAvailableBooks();
        assertEquals(3, available.size());

        Patron patron = patronService.registerPatron("Patron", "patron@example.com");
        lendingService.checkoutBook("ISBN001", patron.getPatronId());

        available = lendingService.getAvailableBooks();
        assertEquals(2, available.size());
    }

    @Test
    @DisplayName("Should get borrowed books correctly")
    void testGetBorrowedBooks() {
        bookService.addBook(new Book("ISBN001", "Book 1", "Author 1", 2020));
        bookService.addBook(new Book("ISBN002", "Book 2", "Author 2", 2020));
        bookService.addBook(new Book("ISBN003", "Book 3", "Author 3", 2020));

        List<Book> borrowed = lendingService.getBorrowedBooks();
        assertEquals(0, borrowed.size());

        Patron patron = patronService.registerPatron("Patron", "patron@example.com");
        lendingService.checkoutBook("ISBN001", patron.getPatronId());
        lendingService.checkoutBook("ISBN002", patron.getPatronId());

        borrowed = lendingService.getBorrowedBooks();
        assertEquals(2, borrowed.size());
    }

    // ===================== BORROWING HISTORY TESTS =====================

    @Test
    @DisplayName("Should track patron borrowing history")
    void testBorrowingHistoryTracking() {
        bookService.addBook(new Book("ISBN001", "Book 1", "Author 1", 2020));
        bookService.addBook(new Book("ISBN002", "Book 2", "Author 2", 2020));

        Patron patron = patronService.registerPatron("Patron", "patron@example.com");

        List<LendingRecord> history = patronService.getBorrowingHistory(patron.getPatronId());
        assertTrue(history.isEmpty());

        lendingService.checkoutBook("ISBN001", patron.getPatronId());
        lendingService.checkoutBook("ISBN002", patron.getPatronId());

        history = patronService.getBorrowingHistory(patron.getPatronId());
        assertEquals(2, history.size());

        // Return one book
        lendingService.returnBook("ISBN001");

        history = patronService.getBorrowingHistory(patron.getPatronId());
        assertEquals(2, history.size()); // History should include returned books
    }

    // ===================== RESERVATION TESTS =====================

    @Test
    @DisplayName("Should reserve unavailable book successfully")
    void testReserveBookSuccess() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron1 = patronService.registerPatron("Patron 1", "patron1@example.com");
        Patron patron2 = patronService.registerPatron("Patron 2", "patron2@example.com");

        // Patron 1 checks out the book
        lendingService.checkoutBook("ISBN001", patron1.getPatronId());

        // Patron 2 reserves it
        lendingService.reserveBook("ISBN001", patron2.getPatronId());

        // Verify reservation
        assertNotNull(lendingService.getReservations().get("ISBN001"));
        assertEquals(1, lendingService.getReservations().get("ISBN001").size());
    }

    @Test
    @DisplayName("Should throw exception when reserving available book")
    void testReserveAvailableBookFails() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron = patronService.registerPatron("Patron", "patron@example.com");

        assertThrows(IllegalStateException.class,
            () -> lendingService.reserveBook("ISBN001", patron.getPatronId()));
    }

    @Test
    @DisplayName("Should throw exception when reserving non-existent book")
    void testReserveNonExistentBook() {
        Patron patron = patronService.registerPatron("Patron", "patron@example.com");

        assertThrows(BookNotFoundException.class,
            () -> lendingService.reserveBook("ISBN999", patron.getPatronId()));
    }

    @Test
    @DisplayName("Should throw exception when non-existent patron tries to reserve")
    void testReserveWithNonExistentPatron() {
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron = patronService.registerPatron("Patron", "patron@example.com");
        lendingService.checkoutBook("ISBN001", patron.getPatronId());

        assertThrows(PatronNotFoundException.class,
            () -> lendingService.reserveBook("ISBN001", "INVALID_PATRON_ID"));
    }

    // ===================== COMPLEX E2E WORKFLOWS =====================

    @Test
    @DisplayName("E2E: Complete checkout-return-checkout workflow")
    void testCompleteCheckoutReturnCheckoutWorkflow() {
        // Setup
        Book book = new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925);
        bookService.addBook(book);

        Patron patron1 = patronService.registerPatron("John Doe", "john@example.com");
        Patron patron2 = patronService.registerPatron("Jane Smith", "jane@example.com");

        // Patron 1 checks out
        LendingRecord record1 = lendingService.checkoutBook("ISBN001", patron1.getPatronId());
        assertEquals(LendingStatus.ACTIVE, record1.getStatus());
        assertEquals(BookStatus.BORROWED, bookService.findByIsbn("ISBN001").get().getStatus());

        // Patron 1 returns
        LendingRecord returnedRecord = lendingService.returnBook("ISBN001");
        assertEquals(LendingStatus.RETURNED, returnedRecord.getStatus());
        assertEquals(BookStatus.AVAILABLE, bookService.findByIsbn("ISBN001").get().getStatus());

        // Patron 2 checks out
        LendingRecord record2 = lendingService.checkoutBook("ISBN001", patron2.getPatronId());
        assertEquals(LendingStatus.ACTIVE, record2.getStatus());
        assertEquals(BookStatus.BORROWED, bookService.findByIsbn("ISBN001").get().getStatus());

        // Verify both patrons have history
        assertEquals(1, patronService.getBorrowingHistory(patron1.getPatronId()).size());
        assertEquals(1, patronService.getBorrowingHistory(patron2.getPatronId()).size());
    }

    @Test
    @DisplayName("E2E: Checkout, reserve when returned, and checkout by reserved patron")
    void testCheckoutReserveAndCheckoutByReservedPatron() {
        // Setup
        Book book = new Book("ISBN001", "Title", "Author", 2020);
        bookService.addBook(book);

        Patron patron1 = patronService.registerPatron("Patron 1", "patron1@example.com");
        Patron patron2 = patronService.registerPatron("Patron 2", "patron2@example.com");

        // Patron 1 checks out
        lendingService.checkoutBook("ISBN001", patron1.getPatronId());
        assertEquals(BookStatus.BORROWED, bookService.findByIsbn("ISBN001").get().getStatus());

        // Patron 2 reserves
        lendingService.reserveBook("ISBN001", patron2.getPatronId());
        assertEquals(BookStatus.RESERVED, bookService.findByIsbn("ISBN001").get().getStatus());

        // Patron 1 returns
        lendingService.returnBook("ISBN001");

        // Book should be available, and reservation should be cleared
        assertEquals(BookStatus.AVAILABLE, bookService.findByIsbn("ISBN001").get().getStatus());

        // Verify reservation was dequeued
        var reservationQueue = lendingService.getReservations().get("ISBN001");
        assertTrue(reservationQueue == null || reservationQueue.isEmpty());
    }

    @Test
    @DisplayName("E2E: Multiple patrons, multiple books, search and manage inventory")
    void testMultiplePatronsMultipleBooksWorkflow() {
        // Add 5 books
        bookService.addBook(new Book("ISBN001", "The Great Gatsby", "F. Scott Fitzgerald", 1925));
        bookService.addBook(new Book("ISBN002", "To Kill a Mockingbird", "Harper Lee", 1960));
        bookService.addBook(new Book("ISBN003", "1984", "George Orwell", 1949));
        bookService.addBook(new Book("ISBN004", "Pride and Prejudice", "Jane Austen", 1813));
        bookService.addBook(new Book("ISBN005", "Animal Farm", "George Orwell", 1945));

        // Register 3 patrons
        Patron patron1 = patronService.registerPatron("John Doe", "john@example.com");
        Patron patron2 = patronService.registerPatron("Jane Smith", "jane@example.com");
        Patron patron3 = patronService.registerPatron("Bob Johnson", "bob@example.com");

        // All patrons checkout books
        lendingService.checkoutBook("ISBN001", patron1.getPatronId());
        lendingService.checkoutBook("ISBN002", patron2.getPatronId());
        lendingService.checkoutBook("ISBN003", patron3.getPatronId());

        // Verify inventory
        assertEquals(2, lendingService.getAvailableBooks().size());
        assertEquals(3, lendingService.getBorrowedBooks().size());
        assertEquals(3, lendingService.getActiveLendings().size());

        // Search by author
        List<Book> orwellBooks = bookService.search(new SearchByAuthor(), "Orwell");
        assertEquals(2, orwellBooks.size()); // 1984 (borrowed) and Animal Farm (available)

        // Return some books
        lendingService.returnBook("ISBN001");
        lendingService.returnBook("ISBN003");

        // Verify updated inventory
        assertEquals(4, lendingService.getAvailableBooks().size());
        assertEquals(1, lendingService.getBorrowedBooks().size());
        assertEquals(1, lendingService.getActiveLendings().size());

        // Patron 3 updates info and checks out another book
        patronService.updatePatron(patron3.getPatronId(), "Bob Johnson", "bob.johnson@example.com");
        lendingService.checkoutBook("ISBN005", patron3.getPatronId());

        // Verify patron history
        assertEquals(2, patronService.getBorrowingHistory(patron3.getPatronId()).size());
    }

    @Test
    @DisplayName("Should find all books")
    void testFindAllBooks() {
        bookService.addBook(new Book("ISBN001", "Book 1", "Author 1", 2020));
        bookService.addBook(new Book("ISBN002", "Book 2", "Author 2", 2020));
        bookService.addBook(new Book("ISBN003", "Book 3", "Author 3", 2020));

        List<Book> allBooks = bookService.findAll();
        assertEquals(3, allBooks.size());
    }

    @Test
    @DisplayName("Should find patron by ID")
    void testFindPatronById() {
        Patron registered = patronService.registerPatron("John Doe", "john@example.com");
        Optional<Patron> found = patronService.findById(registered.getPatronId());

        assertTrue(found.isPresent());
        assertEquals(registered.getPatronId(), found.get().getPatronId());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    @DisplayName("Should not find non-existent patron by ID")
    void testFindNonExistentPatronById() {
        Optional<Patron> found = patronService.findById("INVALID_ID");
        assertTrue(found.isEmpty());
    }
}

