package library.item;

import library.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryItemTest {

    // ---------- loan period depends on the item type ----------

    @Test
    void bookCanBeBorrowedFor21Days() {
        LibraryItem book = new Book("B1", "Clean Code");

        assertEquals(21, book.getLoanPeriodDays());
    }

    @Test
    void dvdCanBeBorrowedFor7Days() {
        LibraryItem dvd = new Dvd("D1", "Inception");

        assertEquals(7, dvd.getLoanPeriodDays());
    }

    @Test
    void magazineCanBeBorrowedFor14Days() {
        LibraryItem magazine = new Magazine("M1", "National Geographic");

        assertEquals(14, magazine.getLoanPeriodDays());
    }

    // ---------- calculateDueDate ----------

    @Test
    void bookDueDateIs21DaysAfterBorrowDate() {
        LibraryItem book = new Book("B1", "Clean Code");

        LocalDate due = book.calculateDueDate(LocalDate.of(2026, 3, 1));

        assertEquals(LocalDate.of(2026, 3, 22), due);
    }

    @Test
    void dueDateCanCrossIntoNextYear() {
        LibraryItem dvd = new Dvd("D1", "Inception");

        LocalDate due = dvd.calculateDueDate(LocalDate.of(2026, 12, 28));

        assertEquals(LocalDate.of(2027, 1, 4), due);
    }

    @Test
    void calculatingDueDateWithoutBorrowDateThrows() {
        LibraryItem book = new Book("B1", "Clean Code");

        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> book.calculateDueDate(null));

        assertEquals("Borrow date must not be null", ex.getMessage());
    }

    // ---------- constructor validation ----------

    @Test
    void itemWithBlankIdIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Book("  ", "Clean Code"));

        assertEquals("Item id must not be empty", ex.getMessage());
    }

    @Test
    void itemWithoutTitleIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Magazine("M1", null));

        assertEquals("Item title must not be empty", ex.getMessage());
    }

    // ---------- equality ----------

    @Test
    void itemsWithSameIdAreEqual() {
        LibraryItem first = new Book("B1", "Clean Code");
        LibraryItem second = new Book("B1", "Clean Code (2nd copy record)");

        assertEquals(first, second);
    }

    @Test
    void itemsWithDifferentIdsAreNotEqual() {
        LibraryItem first = new Book("B1", "Clean Code");
        LibraryItem second = new Book("B2", "Clean Code");

        assertNotEquals(first, second);
    }
}
