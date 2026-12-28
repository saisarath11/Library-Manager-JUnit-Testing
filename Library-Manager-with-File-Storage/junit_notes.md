# JUnit 5 in one page

## Run the tests
- Maven: `mvn test` (report: `target/surefire-reports/`). Gradle: `gradle test` (report: `build/reports/tests/test/index.html`).
- IntelliJ: right-click the `test/java` folder > Run 'All Tests'. VS Code: Testing panel (flask icon).

## Shape of a good test
```java
@Test
@DisplayName("Due date is 14 days after borrowing")
void dueDateIsFourteenDaysLater() {
    Book book = library.borrow("B001", "M101", LocalDate.of(2026, 12, 7));   // Act
    assertEquals(LocalDate.of(2026, 12, 21), book.getDueDate());             // Assert
}
```
One behaviour per test. The name says what should happen. Use fixed dates, never `LocalDate.now()`.

## Assertions you will use
| Assertion | Use |
|---|---|
| `assertEquals(expected, actual)` | values (expected first!) |
| `assertTrue / assertFalse` | yes/no facts |
| `assertThrows(LibraryException.class, () -> ...)` | a rule must refuse something |
| `assertNull / assertNotNull` | cleared or set fields |
| `assertDoesNotThrow(() -> ...)` | it must not crash |

## Files in tests
```java
@TempDir Path dir;   // a fresh folder for each test, deleted afterwards

@Test
void saveThenLoad() throws Exception {
    Path file = dir.resolve("books.csv");
    CsvStore.save(file, library.all());
    assertEquals(library.all(), CsvStore.load(file).books());
}
```
Fixtures for awkward files are in `src/test/resources/` (empty, header only, bad date, duplicate ID, wrong columns).

## Many inputs, one test
```java
@ParameterizedTest
@ValueSource(strings = {"", "101", "m014", "M01", "X014"})
void badMemberIdsAreRefused(String memberId) {
    assertThrows(LibraryException.class, () -> library.borrow("B003", memberId, TODAY));
}
```
(imports: `org.junit.jupiter.params.ParameterizedTest`, `org.junit.jupiter.params.provider.ValueSource`)

## When a test fails
Read the message (expected vs actual). Decide: is the test wrong or the code? Fix the code, re-run everything,
and write the bug in the Bug log sheet of test_plan.xlsx.

## Optional extension: coverage
Add the JaCoCo Maven plugin (`org.jacoco:jacoco-maven-plugin`, goals `prepare-agent` and `report`), run `mvn verify`
and open `target/site/jacoco/index.html`. Aim to cover every branch of `borrow`, `giveBack` and `load`.
