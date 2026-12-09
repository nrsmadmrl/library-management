package library.patron;

import library.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PatronTest {

    private Patron newStudent() {
        return new Patron("P1", "Ayse", new StudentPolicy());
    }

    // ---------- the patron uses its policy (Strategy) ----------

    @Test
    void patronTakesBorrowLimitFromItsPolicy() {
        Patron faculty = new Patron("F1", "Mehmet", new FacultyPolicy());

        assertEquals(10, faculty.getBorrowLimit());
    }

    @Test
    void patronTakesDailyFineFromItsPolicy() {
        Patron student = newStudent();

        assertEquals(100, student.getDailyFineCents());
    }

    @Test
    void patronWorksWithAnyNewPolicy() {
        PatronPolicy guest = new PatronPolicy() {          // a new type, no existing class changed
            public int getBorrowLimit() { return 1; }
            public int getDailyFineCents() { return 200; }
        };
        Patron patron = new Patron("G1", "Guest", guest);

        assertEquals(1, patron.getBorrowLimit());
    }

    // ---------- constructor validation ----------

    @Test
    void patronWithBlankIdIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Patron("", "Ayse", new StudentPolicy()));

        assertEquals("Patron id must not be empty", ex.getMessage());
    }

    @Test
    void patronWithoutNameIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Patron("P1", null, new StudentPolicy()));

        assertEquals("Patron name must not be empty", ex.getMessage());
    }

    @Test
    void patronWithoutPolicyIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Patron("P1", "Ayse", null));

        assertEquals("Patron policy must not be null", ex.getMessage());
    }

    // ---------- fines ----------

    @Test
    void newPatronHasNoUnpaidFine() {
        Patron patron = newStudent();

        assertFalse(patron.hasUnpaidFine());
    }

    @Test
    void addingAFineIncreasesTheUnpaidAmount() {
        Patron patron = newStudent();

        patron.addFine(300);

        assertEquals(300, patron.getUnpaidFineCents());
    }

    @Test
    void addingANegativeFineIsRejected() {
        Patron patron = newStudent();

        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> patron.addFine(-1));

        assertEquals("Fine must not be negative: -1", ex.getMessage());
    }

    @Test
    void payingPartOfTheFineReturnsTheRemainingAmount() {
        Patron patron = newStudent();
        patron.addFine(300);

        int remaining = patron.payFine(100);

        assertEquals(200, remaining);
    }

    @Test
    void payingTheWholeFineClearsIt() {
        Patron patron = newStudent();
        patron.addFine(300);

        patron.payFine(300);

        assertFalse(patron.hasUnpaidFine());
    }

    @Test
    void payingMoreThanTheFineIsRejected() {
        Patron patron = newStudent();
        patron.addFine(300);

        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> patron.payFine(301));

        assertEquals("Payment of 301 is more than the unpaid fine of 300", ex.getMessage());
    }

    @Test
    void payingZeroIsRejected() {
        Patron patron = newStudent();
        patron.addFine(300);

        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> patron.payFine(0));

        assertEquals("Payment must be positive: 0", ex.getMessage());
    }

    // ---------- equality ----------

    @Test
    void patronsWithSameIdAreEqual() {
        assertEquals(new Patron("P1", "Ayse", new StudentPolicy()),
                     new Patron("P1", "Ayse Y.", new StudentPolicy()));
    }
}
