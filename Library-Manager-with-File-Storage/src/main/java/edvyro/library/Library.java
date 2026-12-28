package edvyro.library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Library service enforcing borrow, return, search, and overdue rules. */
public class Library {
    public static final int LOAN_DAYS = 14;

    private final Map<String, Book> books = new LinkedHashMap<>();

    public Library(Collection<Book> initial) {
        for (Book b : initial) {
            books.put(b.getId(), b);
        }
    }

    public List<Book> all() {
        return new ArrayList<>(books.values());
    }

    public Optional<Book> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(books.get(id));
    }

    public Book borrow(String bookId, String memberId, LocalDate today) {
        Book book = find(bookId).orElseThrow(() -> new LibraryException("No book with ID " + bookId));
        if (memberId == null || !memberId.matches("M\\d{3}")) {
            throw new LibraryException("Member IDs look like M014");
        }
        if (!book.isAvailable()) {
            if (memberId.equals(book.getBorrowerId())) {
                throw new LibraryException("You already have this book");
            }
            throw new LibraryException("Book " + bookId + " is already borrowed by " + book.getBorrowerId());
        }
        book.markBorrowed(memberId, today.plusDays(LOAN_DAYS));
        return book;
    }

    public Book giveBack(String bookId) {
        Book book = find(bookId).orElseThrow(() -> new LibraryException("No book with ID " + bookId));
        if (book.isAvailable()) {
            throw new LibraryException("Book " + bookId + " is not currently borrowed");
        }
        book.markReturned();
        return book;
    }

    /** Returns books whose title or author contains text (case-insensitive). Blank text returns an empty list. */
    public List<Book> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String query = text.trim().toLowerCase(Locale.ROOT);
        List<Book> found = new ArrayList<>();
        for (Book b : books.values()) {
            String title = b.getTitle().toLowerCase(Locale.ROOT);
            String author = b.getAuthor().toLowerCase(Locale.ROOT);
            if (title.contains(query) || author.contains(query)) {
                found.add(b);
            }
        }
        return found;
    }

    public List<Book> overdue(LocalDate today) {
        return books.values().stream()
                .filter(b -> !b.isAvailable() && b.getDueDate() != null && b.getDueDate().isBefore(today))
                .sorted(Comparator.comparing(Book::getDueDate))
                .toList();
    }
}
