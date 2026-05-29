# Library Management System

A low-level design implementation of a Library Management System demonstrating core OOP principles, design patterns, and best practices in Java.

---

## 1. JDK Version

**JDK 17** or higher is required to build and run this project.

To verify your JDK version:
```bash
java -version
```

---

## 2. How to Run the Project

### Prerequisites
- JDK 17 or higher installed
- Gradle wrapper included in the project

### Build the Project
```bash
./gradlew build
```

### Run the Application
```bash
./gradlew run
```

Or directly using Java:
```bash
./gradlew build
java -cp build/classes/java/main com.airtribe.library.LibraryApp
```

### Run Tests
```bash
./gradlew test
```

View test results at:
```
build/reports/tests/test/index.html
```

---

## 3. SOLID Principles Applied

### S — Single Responsibility Principle
- **Repositories** handle only data access (`BookRepository`, `PatronRepository`)
- **Services** contain only business logic (`BookService`, `PatronService`, `LendingService`)
- **Observers** handle only event notifications (`NotificationObserver`)
- **Entities** represent only domain models (`Book`, `Patron`, `LendingRecord`)

### O — Open/Closed Principle
- `SearchStrategy` interface allows adding new search implementations (by Author, Title, ISBN) without modifying existing code
- New search types can be created by implementing the interface
- Example: If you need to add search by publisher, you just create a new `SearchByPublisher` class

### L — Liskov Substitution Principle
- All `SearchStrategy` implementations (`SearchByTitle`, `SearchByAuthor`, `SearchByISBN`) are interchangeable
- Services use the interface, not concrete implementations
- Any new search strategy can replace existing ones without breaking the system

### I — Interface Segregation Principle
- `LibraryObserver` has a single focused method: `onEvent()`
- `SearchStrategy` has a single focused method: `search()`
- Clients depend only on methods they actually use

### D — Dependency Inversion Principle
- Services depend on abstractions (repositories and observer interfaces), not concrete implementations
- Constructor injection for all dependencies
- Easy to swap implementations for testing or extending functionality

---

## 4. Design Patterns Used

### Strategy Pattern
**Location:** `com.airtribe.library.strategy`

Provides interchangeable search algorithms without modifying the client code.

- **SearchStrategy** (Interface): Defines contract for search operations
- **SearchByTitle**, **SearchByAuthor**, **SearchByISBN** (Implementations): Specific search implementations
- **Usage:** `BookService` uses `SearchStrategy` to delegate search logic

**Benefits:**
- Clients can choose search algorithm at runtime
- New search strategies can be added without modifying existing code
- Follows Open/Closed Principle

### Observer Pattern
**Location:** `com.airtribe.library.observer`

Decouples event producers (LendingService) from event consumers (NotificationObserver).

- **LibraryEvent** (Enum): Defines event types (BOOK_CHECKED_OUT, BOOK_RETURNED, BOOK_RESERVED, BOOK_AVAILABLE)
- **LibraryObserver** (Interface): Defines observer contract
- **NotificationObserver** (Implementation): Concrete observer that handles notifications/logging
- **Usage:** `LendingService` notifies observers when events occur

**Benefits:**
- Loose coupling between services and notification logic
- Multiple observers can be added (email notifier, SMS notifier, etc.) without changing core logic
- Event handling is extensible and maintainable

---

## Project Structure

```
src/
├── main/
│   ├── java/com/airtribe/library/
│   │   ├── entity/           # Core domain models
│   │   ├── enums/            # Status enumerations
│   │   ├── repository/       # Data access layer
│   │   ├── service/          # Business logic layer
│   │   ├── observer/         # Event notification system
│   │   ├── strategy/         # Search strategies
│   │   ├── exception/        # Custom exceptions
│   │   └── LibraryApp.java   # Entry point
│   └── resources/
│       └── logback.xml       # Logging configuration
└── test/
    └── java/com/airtribe/library/
        └── LibraryManagementE2ETest.java  # Integration tests
```

---

## Key Features

- ✅ **Book Management**: Add, remove, update, and search books
- ✅ **Patron Management**: Register and manage library patrons
- ✅ **Lending System**: Checkout and return books with history tracking
- ✅ **Search Capabilities**: Find books by title, author, or ISBN
- ✅ **Event Notifications**: Observer-based event system for library operations
- ✅ **Comprehensive Logging**: SLF4J + Logback for application logging
- ✅ **Unit & Integration Tests**: Full test coverage

---

## Dependencies

- **SLF4J 2.0.9**: Simple Logging Facade
- **Logback 1.4.11**: Logging implementation
- **JUnit 6.0.0**: Testing framework
- **Gradle 8.x**: Build tool

---

## Example Usage

```java
// Create repositories
BookRepository bookRepository = new BookRepository();
PatronRepository patronRepository = new PatronRepository();

// Create observers
List<LibraryObserver> observers = Arrays.asList(new NotificationObserver());

// Create services
BookService bookService = new BookService(bookRepository, observers);
PatronService patronService = new PatronService(patronRepository);
LendingService lendingService = new LendingService(bookRepository, patronRepository, observers);

// Add books
Book book = new Book("978-0-13-110362-7", "The Java Programming Language", "James Gosling", 2005);
bookService.addBook(book);

// Register patron
Patron patron = patronService.registerPatron("John Doe", "john@example.com");

// Checkout book
LendingRecord record = lendingService.checkoutBook("978-0-13-110362-7", patron.getPatronId());

// Search books
List<Book> results = bookService.search(new SearchByTitle(), "Java");
```

---

## Testing

Run all tests:
```bash
./gradlew test
```

E2E tests covering:
- Book operations (add, update, remove)
- Patron registration and management
- Checkout and return workflows
- Search functionality
- Borrowing history tracking

## Class relationship diagram
![class-diagram.png](docs/class-diagram.png)

---

