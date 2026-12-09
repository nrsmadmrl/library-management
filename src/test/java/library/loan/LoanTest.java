package library.loan;

import library.exception.InvalidInputException;
import library.exception.ItemNotBorrowedException;
import library.item.Book;
import library.item.Dvd;
import library.patron.FacultyPolicy;
import library.patron.Patron;
import library.patron.StudentPolicy;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    private static final LocalDate BORROWED = LocalDate.of(2026, 3, 1);
    private static final LocalDate BOOK_DUE = LocalDate.of(2026, 3, 22);   // 21 days later

    private final Patron student = new Patron("S1", "Ayse", new StudentPolicy());
    private final Patron faculty = new Patron("F1", "Mehmet", new FacultyPolicy());

    private Loan studentBookLoan() {
        return new Loan(new Book("B1", "Clean Code"), student, BORROWED);
    }

    // ---------- creating a loan ----------

    @Test
    void dueDateDependsOnTheItemType() {
        Loan loan = new Loan(new Dvd("D1", "Inception"), student, BORROWED);

        assertEquals(LocalDate.of(2026, 3, 8), loan.getDueDate());
    }

    @Test
    void loanWithoutItemIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Loan(null, student, BORROWED));

        assertEquals("Item, patron and borrow date are required for a loan", ex.getMessage());
    }

    // ---------- returning ----------

    @Test
    void newLoanIsNotReturned() {
        assertFalse(studentBookLoan().isReturned());
    }

    @Test
    void markingReturnedClosesTheLoan() {
        Loan loan = studentBookLoan();

        loan.markReturned(BOOK_DUE);

        assertTrue(loan.isReturned());
    }

    @Test
    void returningTheSameLoanTwiceThrows() {
        Loan loan = studentBookLoan();
        loan.markReturned(BOOK_DUE);

        ItemNotBorrowedException ex = assertThrows(ItemNotBorrowedException.class,
                () -> loan.markReturned(BOOK_DUE));

        assertEquals("Item is not borrowed, cannot return: B1", ex.getMessage());
    }

    @Test
    void returnDateBeforeBorrowDateIsRejected() {
        Loan loan = studentBookLoan();

        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> loan.markReturned(LocalDate.of(2026, 2, 28)));

        assertEquals("Date 2026-02-28 is before the borrow date 2026-03-01", ex.getMessage());
    }

    // ---------- overdue (edges: due date and the day after) ----------

    @Test
    void loanIsNotOverdueOnItsDueDate() {
        assertFalse(studentBookLoan().isOverdue(BOOK_DUE));
    }

    @Test
    void loanIsOverdueTheDayAfterItsDueDate() {
        assertTrue(studentBookLoan().isOverdue(BOOK_DUE.plusDays(1)));
    }

    @Test
    void returnedLoanIsNeverOverdue() {
        Loan loan = studentBookLoan();
        loan.markReturned(BOOK_DUE);

        assertFalse(loan.isOverdue(BOOK_DUE.plusDays(30)));
    }

    @Test
    void checkingOverdueWithoutDateIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> studentBookLoan().isOverdue(null));

        assertEquals("Date must not be null", ex.getMessage());
    }

    // ---------- fines ----------

    @Test
    void returningOnTheDueDateCostsNothing() {
        Loan loan = studentBookLoan();
        loan.markReturned(BOOK_DUE);

        assertEquals(0, loan.calculateFine(BOOK_DUE));
    }

    @Test
    void studentPaysOneDayFineForOneLateDay() {
        Loan loan = studentBookLoan();
        loan.markReturned(BOOK_DUE.plusDays(1));

        assertEquals(100, loan.calculateFine(BOOK_DUE.plusDays(1)));
    }

    @Test
    void facultyPaysLessForTheSameLateness() {
        Loan loan = new Loan(new Book("B2", "Refactoring"), faculty, BORROWED);
        loan.markReturned(BOOK_DUE.plusDays(3));

        assertEquals(150, loan.calculateFine(BOOK_DUE.plusDays(3)));
    }

    @Test
    void fineOfAReturnedLoanStopsGrowing() {
        Loan loan = studentBookLoan();
        loan.markReturned(BOOK_DUE.plusDays(2));

        assertEquals(200, loan.calculateFine(BOOK_DUE.plusDays(40)));
    }

    @Test
    void fineOfAnOpenLoanIsCountedUntilTheGivenDate() {
        Loan loan = studentBookLoan();

        assertEquals(500, loan.calculateFine(BOOK_DUE.plusDays(5)));
    }

    @Test
    void overdueDaysAreZeroBeforeTheDueDate() {
        assertEquals(0, studentBookLoan().calculateOverdueDays(BOOK_DUE.minusDays(1)));
    }
}
