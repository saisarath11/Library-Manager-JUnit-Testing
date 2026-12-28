# Library Manager with File Storage & JUnit 5 Testing

## 1. Project Title

**Library Manager with File Storage and Automated JUnit 5 Testing**  
Edvyro Java Development Internship — **Task 3** & **Task 4**

## 2. Project Overview

This repository combines two connected phases of the Edvyro Java Development Internship:

- **Task 2 – Library Manager with File Storage:** A console-based Java application that loads book records from CSV files, manages borrowing and returning with automatic 14-day due dates, supports case-insensitive title/author search and sorted overdue reporting, validates malformed CSV rows, and saves updates safely using temporary-file replacement.
- **Task 4 – Unit Testing with JUnit 5:** A Maven-based JUnit 5 extension added alongside the original application inside the same repository. It provides 28 automated test executions covering borrowing, returning, searching, overdue sorting, CSV loading, and CSV saving, plus fixes for the real bugs uncovered in the Task 4 starter code.

Both implementations coexist cleanly in this project so reviewers can run the original console application and the Maven/JUnit 5 test suite independently.

## 3. Features

### Task 2 – Library Manager with File Storage
- Book management using object-oriented Java (`Book`, `Status`, `Library`, `CsvStore`).
- Borrow and return books with validation (`LibraryException`).
- CSV-based file storage using `java.nio.file`.
- Automatic 14-day due date calculation using `java.time.LocalDate`.
- Case-insensitive partial search by book title or author.
- Overdue book report showing borrowed books due before today, sorted earliest due date first.
- CSV validation that skips blank lines quietly, skips malformed rows with line-numbered warnings, handles duplicate IDs by keeping the first valid record, and retains all valid rows.
- Safe file saving using a sibling `.tmp` file with atomic move fallback and cleanup on failure.
- Interactive console menu with library summary and unsaved-changes confirmation prompt on exit.
- Original `SelfCheck` verification program (14 checks).

### Task 4 – Unit Testing with JUnit 5
- Maven project configuration (`pom.xml`) targeting Java 17 with JUnit Jupiter `5.11.4` and Maven Surefire `3.5.2`.
- Automated JUnit 5 test suite (`LibraryTest.java`) organized with Arrange–Act–Assert.
- Deterministic tests using a fixed `LocalDate` (`2026-12-07`) and isolated file I/O using `@TempDir`.
- Parameterized testing (`@ParameterizedTest` / `@ValueSource`) for invalid member IDs.
- Dedicated CSV test fixtures for empty files, header-only files, invalid dates, duplicate IDs, wrong column counts, and the 6-book sample dataset.
- Bug fixes discovered directly through failing JUnit tests in `src/main/java/edvyro/library/`.

## 4. Technologies Used

- **Language:** Java 17 or newer (compiled with release 17; tested on OpenJDK 25.0.3)
- **Build & Test Tool (Task 4):** Apache Maven (compiler plugin `3.13.0`, Surefire plugin `3.5.2`)
- **Testing Framework (Task 4):** JUnit Jupiter `5.11.4`
- **File & Date APIs:** `java.nio.file`, `java.time.LocalDate`
- **Collections:** `ArrayList`, `LinkedHashMap`, `HashSet`
- **Task 2 External Dependencies:** None (Java standard library only)

## 5. Project Structure

```text
Library-Manager-with-File-Storage/
├── data/                                   # Task 2 CSV datasets
│   ├── library-records-sample.csv          # 6-book sample dataset
│   ├── library-records-test.csv            # Valid + malformed rows test dataset
│   └── README.md
├── src/
│   ├── edvyro/
│   │   └── library/                        # Task 2: Original console application
│   │       ├── Book.java
│   │       ├── CsvStore.java
│   │       ├── Library.java
│   │       ├── LibraryApp.java
│   │       ├── LibraryException.java
│   │       ├── LoadResult.java
│   │       ├── Main.java
│   │       ├── SelfCheck.java
│   │       └── Status.java
│   ├── main/
│   │   └── java/
│   │       └── edvyro/
│   │           └── library/                # Task 4: Maven source (with bug fixes)
│   │               ├── Book.java
│   │               ├── CsvStore.java
│   │               ├── Library.java
│   │               ├── LibraryException.java
│   │               ├── LoadResult.java
│   │               └── Status.java
│   └── test/
│       ├── java/
│       │   └── edvyro/
│       │       └── library/
│       │           └── LibraryTest.java    # Task 4: JUnit 5 test suite
│       └── resources/                      # Task 4: JUnit CSV test fixtures
│           ├── bad-date.csv
│           ├── duplicate-id.csv
│           ├── empty.csv
│           ├── header-only.csv
│           ├── library-records-sample.csv
│           └── wrong-columns.csv
├── .gitignore
├── junit_notes.md                          # JUnit 5 quick reference notes
├── pom.xml                                 # Maven build configuration (Task 4)
└── README.md
```

## 6. Task 2 – Library Manager with File Storage

Located under `src/edvyro/library/` and `data/`, this is the original standalone console application with no external libraries:

- **`Book.java`** – Models a book with private fields, getters, availability check, and controlled borrow/return state transitions.
- **`Status.java`** – Enum (`AVAILABLE`, `BORROWED`) with CSV parsing and validation.
- **`LoadResult.java`** – Java record holding loaded books and warning messages.
- **`LibraryException.java`** – Custom unchecked exception for business-rule violations.
- **`Library.java`** – Core business rules for borrowing (member ID `M` + 3 digits, 14-day loan), returning, case-insensitive search, and sorted overdue reporting.
- **`CsvStore.java`** – Resilient CSV loader (`split(",", -1)` with line-numbered warnings, quiet blank-line skipping, duplicate ID protection) and safe writer (`.tmp` file, atomic move fallback, cleanup on error).
- **`LibraryApp.java`** – 8-option console menu, formatted book table, input validation, summary view, and unsaved-changes exit prompt.
- **`Main.java`** – Entry point accepting an optional CSV path argument (defaulting to `data/library-records-sample.csv`).
- **`SelfCheck.java`** – Built-in 14-check verification suite (`14 passed, 0 failed`).

**Expected CSV format:**

```csv
book_id,title,author,category,year,status,borrower_id,due_date
```

## 7. Task 4 – Unit Testing with JUnit 5

Located under `src/main/java/`, `src/test/java/`, and `src/test/resources/`, this Maven extension tests the core `Library` and `CsvStore` classes using JUnit Jupiter 5 without modifying the original Task 2 console files.

### Test Coverage (`LibraryTest.java`)

| Category | Scenarios Covered |
|---|---|
| Starter Examples | Borrowing an available book, loading the 6-book sample file with no warnings, missing file returns empty list with 1 warning |
| Borrow Rules | Due date is exactly 14 days after borrow date, rejecting already-borrowed book by another member, rejecting already-borrowed book by same member, rejecting 6 invalid member IDs (`""`, `"101"`, `"m014"`, `"M01"`, `"M0145"`, `"X014"`), rejecting unknown book ID |
| Return Rules | Returning a borrowed book clears borrower ID and due date, rejecting return of an available book, rejecting return of an unknown book ID |
| Search Rules | Partial title search, author search ignoring case, case-insensitive title search (`"clean"` / `"CLEAN"`), empty/blank search returns empty list safely |
| CSV Loading | Empty file (`empty.csv`), header-only file (`header-only.csv`), invalid date row (`bad-date.csv`), duplicate ID keeps first record with warning (`duplicate-id.csv`), wrong column count (`wrong-columns.csv`) |
| CSV Saving (`@TempDir`) | Save and reload preserves all book records with no warnings, saving an empty collection creates a valid header-only CSV |
| Overdue Report | Filters to borrowed books due before `2026-12-07` and sorts earliest due date first (`B004` before `B002`) |

## 8. Bugs Identified and Fixed

Running the JUnit 5 test suite against the unmodified Task 4 starter code exposed **8 failing test cases** corresponding to the following real bugs in `src/main/java/edvyro/library/`:

| # | Test / Scenario | Bug Found in Starter Code | Fix Applied |
|---|---|---|---|
| 1 | `borrowAlreadyBorrowedByAnotherMemberIsRejected` | `Library.borrow()` only rejected loans when `memberId.equals(book.getBorrowerId())`, allowing another member to overwrite an active loan. | Rejected borrowing whenever `!book.isAvailable()` in `src/main/java/edvyro/library/Library.java`. |
| 2 | `borrowSetsDueDateFourteenDaysLater` | Due date was `2026-12-20` instead of `2026-12-21` because `Library.borrow()` added `LOAN_DAYS - 1` (13 days). | Changed to `today.plusDays(LOAN_DAYS)` in `src/main/java/edvyro/library/Library.java`. |
| 3 | `returnAvailableBookIsRejected` | `Library.giveBack()` allowed returning an available book without throwing `LibraryException`. | Added an availability check throwing `LibraryException` when `book.isAvailable()` in `src/main/java/edvyro/library/Library.java`. |
| 4 | `searchIgnoresCase`, `searchFindsByAuthorIgnoringCase` | `Library.search()` used case-sensitive `contains()`, missing `"clean"`, `"CLEAN"`, and `"tanenbaum"`. | Normalized query, title, and author using `toLowerCase(Locale.ROOT)` in `src/main/java/edvyro/library/Library.java`. |
| 5 | `searchWithEmptyTextReturnsEmptyList` | Empty/blank search text matched all books instead of safely returning no results. | Returned `List.of()` when `text == null || text.isBlank()` in `src/main/java/edvyro/library/Library.java`. |
| 6 | `loadEmptyFileDoesNotCrash` | `CsvStore.load()` called `lines.get(0)` without checking for empty files, throwing `IndexOutOfBoundsException` on `empty.csv`. | Returned an empty `LoadResult` early when `lines.isEmpty()` in `src/main/java/edvyro/library/CsvStore.java`. |
| 7 | `loadDuplicateIdKeepsFirstAndWarns` | `CsvStore.load()` called `byId.put(b.getId(), b)`, silently replacing `"First Copy"` with `"Second Copy"` without a warning. | Checked `byId.containsKey(b.getId())` to keep the first record and log a `"Line N: duplicate book ID ..."` warning in `src/main/java/edvyro/library/CsvStore.java`. |

In addition, `CsvStore.save()` in `src/main/java/edvyro/library/CsvStore.java` was hardened to create parent directories when needed, use `ATOMIC_MOVE` with fallback to `REPLACE_EXISTING`, and clean up the `.tmp` file if writing or moving fails.

## 9. Automated Test Results

### JUnit 5 Suite (Task 4 — Verified via Maven)

Maven tests were executed using the bundled `mvn.cmd` executable from the VS Code Oracle Java extension:

- **Tests run:** 28
- **Passed:** 28
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0
- **Build status:** `BUILD SUCCESS`

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running edvyro.library.LibraryTest
[INFO] Tests run: 28, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.201 s -- in edvyro.library.LibraryTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 28, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

### Task 2 `SelfCheck` Suite

The original standalone check program passed all 14 checks:

```text
PASS  sample file: 6 books, no warnings
PASS  B002 is borrowed by M014, due 2026-09-05
PASS  test file: 19 good books and 6 warnings
PASS  duplicate B003 keeps the first title
PASS  missing file: no books, one warning
PASS  borrow B001 today: due 2026-12-21
PASS  borrowing B001 again is refused
PASS  bad member ID is refused
PASS  unknown book is refused
PASS  returning an available book is refused
PASS  returning B002 makes it available
PASS  search ignores case
PASS  overdue on 2026-12-07 is B004 only (B002 was returned)
PASS  save then load gives the same books

14 passed, 0 failed
```

## 10. How to Run the Original Application

Compile and run the Task 2 console application from the project root:

```bash
javac -d out src/edvyro/library/*.java
java -cp out edvyro.library.Main data/library-records-sample.csv
```

To test loading the malformed dataset:

```bash
java -cp out edvyro.library.Main data/library-records-test.csv
```

To run the original `SelfCheck` verification:

```bash
java -cp out edvyro.library.SelfCheck
```

## 11. How to Run JUnit Tests

Run the JUnit 5 test suite with Maven:

```bash
mvn clean test
```

Run the complete Maven verification and packaging lifecycle:

```bash
mvn clean verify
```

> **Note:** If `mvn` is not installed on your system `PATH`, run it using your IDE's bundled Maven executable (for example, the bundled `mvn.cmd` used to verify this project).

## 12. Sample Output

### Loading `data/library-records-test.csv` (Task 2)

```text
Warning: Line 10: invalid due date "2026-13-40"
Warning: Line 12: duplicate book ID "B003"
Warning: Line 18: expected 8 columns, found 3
Warning: Line 21: unknown status "lost"
Warning: Line 23: borrowed book is missing borrower ID
Warning: Line 25: invalid year "abcd"
Loaded 19 books from data\library-records-test.csv
```

### Interactive Session (`data/library-records-sample.csv`)

```text
Loaded 6 books from data\library-records-sample.csv

========================================
       LIBRARY MANAGEMENT SYSTEM
========================================

1. Display All Books
2. Search Books by Title or Author
3. Borrow a Book
4. Return a Book
5. View Overdue Books
6. Display Library Summary
7. Save Library Records
8. Exit

========================================
Choose an option (1-8): 1
ID     Title                            Author                         Category          Year  Status     Borrower  Due Date
------------------------------------------------------------------------------------------------------------------------------
B001   The Pragmatic Programmer         Andrew Hunt and David Thomas   Software          1999  available  -         -
B002   Clean Code                       Robert C Martin                Software          2008  borrowed   M014      2026-09-05
B003   Introduction to Algorithms       Thomas H Cormen et al          Computer Science  2022  available  -         -
B004   The Design of Everyday Things    Don Norman                     Design            2013  borrowed   M022      2026-08-29
B005   Deep Work                        Cal Newport                    Productivity      2016  available  -         -
B006   Computer Networks                Andrew S Tanenbaum and Dav...  Networking        2021  available  -         -

Choose an option (1-8): 2
Enter title or author to search: clean
Found 1 matching book(s):
ID     Title                            Author                         Category          Year  Status     Borrower  Due Date
------------------------------------------------------------------------------------------------------------------------------
B002   Clean Code                       Robert C Martin                Software          2008  borrowed   M014      2026-09-05

Choose an option (1-8): 3
Enter Book ID: B001
Enter Member ID (e.g., M014): M101
Success: Borrowed "The Pragmatic Programmer" to M101. Due date: 2027-01-09

Choose an option (1-8): 3
Enter Book ID: B001
Enter Member ID (e.g., M014): M102
Error: Book B001 is already borrowed by M101.

Choose an option (1-8): 3
Enter Book ID: B003
Enter Member ID (e.g., M014): 99
Error: Invalid member ID "99". Use format M followed by 3 digits (e.g., M014).

Choose an option (1-8): 4
Enter Book ID: B002
Success: Returned "Clean Code". It is now available.

Choose an option (1-8): 4
Enter Book ID: B002
Error: Book B002 is not currently borrowed.

Choose an option (1-8): 5
Overdue books as of 2026-12-26 (earliest due date first):
ID     Title                            Author                         Category          Year  Status     Borrower  Due Date
------------------------------------------------------------------------------------------------------------------------------
B004   The Design of Everyday Things    Don Norman                     Design            2013  borrowed   M022      2026-08-29

Choose an option (1-8): 6
Library Summary (as of 2026-12-26):
- Total books     : 6
- Available books : 4
- Borrowed books  : 2
- Overdue books   : 1
- Unsaved changes : Yes

Choose an option (1-8): 8
You have unsaved changes. Save before exiting? (y/n/c to cancel): n
Exiting without saving changes. Goodbye!
```

## 13. Future Improvements

- Consolidate the Task 2 console classes (`LibraryApp`, `Main`) into the Maven source layout so a single build covers both the CLI and test suite.
- Add JaCoCo code coverage reporting to `pom.xml`.
- Add GitHub Actions CI to execute `mvn -B test` automatically on every push and pull request.
- Support adding/removing books, managing member records, and recording loan history logs.

## 14. Author

**Sarath G.**  
Edvyro Java Development Internship — Task 3 & Task 4
