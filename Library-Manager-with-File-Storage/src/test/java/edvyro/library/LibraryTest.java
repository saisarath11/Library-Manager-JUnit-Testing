package edvyro.library;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * JUnit 5 test suite for Library and CsvStore.
 * Preserves the three starter example tests and covers borrow, return, search,
 * CSV loading, CSV saving, and overdue reporting using Arrange-Act-Assert.
 */
class LibraryTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);
    private static final Path FIXTURES = Path.of("src/test/resources");

    private Library library;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        library = new Library(CsvStore.load(FIXTURES.resolve("library-records-sample.csv")).books());
    }

    // --- Starter example tests (preserved) ---

    @Test
    @DisplayName("Borrowing an available book marks it borrowed by that member")
    void borrowAvailableBook() {
        Book book = library.borrow("B001", "M101", TODAY);

        assertFalse(book.isAvailable());
        assertEquals("M101", book.getBorrowerId());
    }

    @Test
    @DisplayName("The sample file loads six books with no warnings")
    void loadSample() {
        LoadResult result = CsvStore.load(FIXTURES.resolve("library-records-sample.csv"));

        assertEquals(6, result.books().size());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    @DisplayName("A missing file gives no books and one warning")
    void missingFile() {
        LoadResult result = CsvStore.load(FIXTURES.resolve("no-such-file.csv"));

        assertTrue(result.books().isEmpty());
        assertEquals(1, result.warnings().size());
    }

    // --- Borrow tests ---

    @Test
    @DisplayName("Borrowing sets the due date to exactly 14 days after the supplied date")
    void borrowSetsDueDateFourteenDaysLater() {
        // Arrange
        LocalDate expectedDue = LocalDate.of(2026, 12, 21);

        // Act
        Book book = library.borrow("B001", "M101", TODAY);

        // Assert
        assertAll(
                () -> assertEquals(Status.BORROWED, book.getStatus()),
                () -> assertEquals("M101", book.getBorrowerId()),
                () -> assertEquals(expectedDue, book.getDueDate())
        );
    }

    @Test
    @DisplayName("Borrowing a book already borrowed by another member is rejected")
    void borrowAlreadyBorrowedByAnotherMemberIsRejected() {
        // Arrange: B002 is already borrowed by M014 in the sample fixture

        // Act & Assert
        assertThrows(LibraryException.class, () -> library.borrow("B002", "M101", TODAY));
    }

    @Test
    @DisplayName("Borrowing a book already borrowed by the same member is rejected")
    void borrowAlreadyBorrowedBySameMemberIsRejected() {
        // Arrange: B002 is already borrowed by M014 in the sample fixture

        // Act & Assert
        assertThrows(LibraryException.class, () -> library.borrow("B002", "M014", TODAY));
    }

    @ParameterizedTest(name = "Invalid member ID \"{0}\" is rejected")
    @ValueSource(strings = {"", "101", "m014", "M01", "M0145", "X014"})
    @DisplayName("Borrowing with an invalid member ID is rejected")
    void borrowWithInvalidMemberIdIsRejected(String badMemberId) {
        assertThrows(LibraryException.class, () -> library.borrow("B003", badMemberId, TODAY));
    }

    @Test
    @DisplayName("Borrowing an unknown book ID is rejected")
    void borrowUnknownBookIsRejected() {
        assertThrows(LibraryException.class, () -> library.borrow("B999", "M101", TODAY));
    }

    // --- Return tests ---

    @Test
    @DisplayName("Returning a borrowed book marks it available and clears borrower and due date")
    void returnBorrowedBookClearsLoanDetails() {
        // Arrange: B002 is borrowed by M014, due 2026-09-05

        // Act
        Book book = library.giveBack("B002");

        // Assert
        assertAll(
                () -> assertTrue(book.isAvailable()),
                () -> assertEquals(Status.AVAILABLE, book.getStatus()),
                () -> assertNull(book.getBorrowerId()),
                () -> assertNull(book.getDueDate())
        );
    }

    @Test
    @DisplayName("Returning an already available book is rejected")
    void returnAvailableBookIsRejected() {
        // Arrange: B005 is available in the sample fixture

        // Act & Assert
        assertThrows(LibraryException.class, () -> library.giveBack("B005"));
    }

    @Test
    @DisplayName("Returning an unknown book ID is rejected")
    void returnUnknownBookIsRejected() {
        assertThrows(LibraryException.class, () -> library.giveBack("B999"));
    }

    // --- Search tests ---

    @Test
    @DisplayName("Search finds a book by partial title")
    void searchFindsByTitle() {
        List<Book> matches = library.search("Pragmatic");

        assertEquals(List.of("B001"), ids(matches));
    }

    @Test
    @DisplayName("Search finds a book by author ignoring case")
    void searchFindsByAuthorIgnoringCase() {
        List<Book> matches = library.search("tanenbaum");

        assertEquals(List.of("B006"), ids(matches));
    }

    @Test
    @DisplayName("Search ignores upper and lower case differences")
    void searchIgnoresCase() {
        List<Book> lower = library.search("clean");
        List<Book> upper = library.search("CLEAN");

        assertAll(
                () -> assertEquals(List.of("B002"), ids(lower)),
                () -> assertEquals(List.of("B002"), ids(upper))
        );
    }

    @Test
    @DisplayName("Search with empty text safely returns an empty list")
    void searchWithEmptyTextReturnsEmptyList() {
        assertAll(
                () -> assertTrue(library.search("").isEmpty()),
                () -> assertTrue(library.search("   ").isEmpty())
        );
    }

    // --- CSV loading tests ---

    @Test
    @DisplayName("Empty CSV file loads zero books without crashing")
    void loadEmptyFileDoesNotCrash() {
        // Act
        LoadResult result = assertDoesNotThrow(() -> CsvStore.load(FIXTURES.resolve("empty.csv")));

        // Assert
        assertTrue(result.books().isEmpty());
    }

    @Test
    @DisplayName("Header-only CSV file loads zero books with no warnings")
    void loadHeaderOnlyFile() {
        LoadResult result = CsvStore.load(FIXTURES.resolve("header-only.csv"));

        assertAll(
                () -> assertTrue(result.books().isEmpty()),
                () -> assertTrue(result.warnings().isEmpty())
        );
    }

    @Test
    @DisplayName("Invalid date row is skipped with a line-number warning while valid rows load")
    void loadBadDateRowSkipsWithLineNumberWarning() {
        LoadResult result = CsvStore.load(FIXTURES.resolve("bad-date.csv"));

        assertAll(
                () -> assertEquals(List.of("B001", "B003"), ids(result.books())),
                () -> assertEquals(1, result.warnings().size()),
                () -> assertTrue(result.warnings().get(0).contains("Line 3"))
        );
    }

    @Test
    @DisplayName("Duplicate book ID keeps the first valid record and logs a warning")
    void loadDuplicateIdKeepsFirstAndWarns() {
        LoadResult result = CsvStore.load(FIXTURES.resolve("duplicate-id.csv"));

        assertAll(
                () -> assertEquals(List.of("B001", "B002"), ids(result.books())),
                () -> assertEquals("First Copy", result.books().get(0).getTitle()),
                () -> assertEquals(1, result.warnings().size()),
                () -> assertTrue(result.warnings().get(0).contains("Line 4"))
        );
    }

    @Test
    @DisplayName("Row with wrong number of columns is skipped with a warning")
    void loadWrongColumnsSkipsWithWarning() {
        LoadResult result = CsvStore.load(FIXTURES.resolve("wrong-columns.csv"));

        assertAll(
                () -> assertEquals(List.of("B001"), ids(result.books())),
                () -> assertEquals(1, result.warnings().size()),
                () -> assertTrue(result.warnings().get(0).contains("Line 3"))
        );
    }

    // --- CSV saving tests ---

    @Test
    @DisplayName("Saving and reloading preserves all book records with no warnings")
    void saveThenLoadPreservesBooks() throws Exception {
        // Arrange
        Path file = tempDir.resolve("books.csv");
        library.borrow("B001", "M101", TODAY);
        library.giveBack("B002");

        // Act
        CsvStore.save(file, library.all());
        LoadResult reloaded = CsvStore.load(file);

        // Assert
        assertAll(
                () -> assertEquals(library.all(), reloaded.books()),
                () -> assertTrue(reloaded.warnings().isEmpty())
        );
    }

    @Test
    @DisplayName("Saving an empty collection produces a valid header-only CSV")
    void saveEmptyCollectionCreatesHeaderOnlyCsv() throws Exception {
        // Arrange
        Path file = tempDir.resolve("empty-saved.csv");

        // Act
        CsvStore.save(file, List.of());
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        LoadResult reloaded = CsvStore.load(file);

        // Assert
        assertAll(
                () -> assertEquals(List.of(CsvStore.HEADER), lines),
                () -> assertTrue(reloaded.books().isEmpty()),
                () -> assertTrue(reloaded.warnings().isEmpty())
        );
    }

    // --- Overdue test ---

    @Test
    @DisplayName("Overdue returns only borrowed books due before today sorted by earliest due date")
    void overdueFiltersAndSortsByEarliestDueDate() {
        // Arrange: B004 due 2026-08-29, B002 due 2026-09-05; borrow B001 due 2026-12-21 (not overdue)
        library.borrow("B001", "M101", TODAY);

        // Act
        List<Book> overdue = library.overdue(TODAY);

        // Assert
        assertEquals(List.of("B004", "B002"), ids(overdue));
    }

    private static List<String> ids(List<Book> books) {
        return books.stream().map(Book::getId).toList();
    }
}
