package library.service;

import library.exception.BorrowLimitExceededException;
import library.exception.DuplicateEntryException;
import library.exception.InvalidInputException;
import library.exception.LibraryException;
import library.exception.ItemNotAvailableException;
import library.exception.ItemNotBorrowedException;
import library.exception.ItemNotFoundException;
import library.exception.PatronNotFoundException;
import library.exception.UnpaidFineException;
import library.item.Book;
import library.item.Dvd;
import library.item.Magazine;
import library.loan.Loan;
import library.patron.FacultyPolicy;
import library.patron.Patron;
import library.patron.StudentPolicy;
import library.repository.InMemoryItemRepository;
import library.repository.InMemoryPatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 3, 1);
    private static final LocalDate BOOK_DUE = LocalDate.of(2026, 3, 22);   // book: 21 days

    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library(new InMemoryItemRepository(), new InMemoryPatronRepository());
        library.addItem(new Book("B1", "Clean Code"));
        library.addItem(new Book("B2", "Refactoring"));
        library.addItem(new Dvd("D1", "Inception"));
        library.addItem(new Magazine("M1", "Bilim Teknik"));
        library.registerPatron(new Patron("S1", "Ayse", new StudentPolicy()));
        library.registerPatron(new Patron("F1", "Mehmet", new FacultyPolicy()));
    }

    // ---------- creating the library ----------

    @Test
    void libraryWithoutRepositoriesIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Library(null, new InMemoryPatronRepository()));

        assertEquals("Repositories must not be null", ex.getMessage());
    }

    // ---------- addItem ----------

    @Test
    void addedItemIsAvailable() {
        library.addItem(new Book("B3", "Effective Java"));

        assertTrue(library.isAvailable("B3"));
    }

    @Test
    void addingAnItemWithAnExistingIdThrows() {
        DuplicateEntryException ex = assertThrows(DuplicateEntryException.class,
                () -> library.addItem(new Dvd("B1", "Another")));

        assertEquals("An entry with this id already exists: B1", ex.getMessage());
    }

    @Test
    void addingANullItemIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> library.addItem(null));

        assertEquals("Item must not be null", ex.getMessage());
    }

    @Test
    void checkingAvailabilityOfAnUnknownItemThrows() {
        assertThrows(ItemNotFoundException.class, () -> library.isAvailable("X9"));
    }

    // ---------- registerPatron ----------

    @Test
    void registeredPatronStartsWithNoLoans() {
        library.registerPatron(new Patron("S2", "Zeynep", new StudentPolicy()));

        assertEquals(0, library.getActiveLoans("S2").size());
    }

    @Test
    void registeringAPatronWithAnExistingIdThrows() {
        DuplicateEntryException ex = assertThrows(DuplicateEntryException.class,
                () -> library.registerPatron(new Patron("S1", "Someone", new StudentPolicy())));

        assertEquals("An entry with this id already exists: S1", ex.getMessage());
    }

    @Test
    void registeringANullPatronIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> library.registerPatron(null));

        assertEquals("Patron must not be null", ex.getMessage());
    }

    // ---------- borrow ----------

    @Test
    void borrowingCreatesALoanWithTheRightDueDate() {
        Loan loan = library.borrow("S1", "B1", DAY_1);

        assertEquals(BOOK_DUE, loan.getDueDate());
    }

    @Test
    void borrowedItemIsNoLongerAvailable() {
        library.borrow("S1", "B1", DAY_1);

        assertFalse(library.isAvailable("B1"));
    }

    @Test
    void borrowingAnItemThatIsAlreadyOutThrows() {
        library.borrow("S1", "B1", DAY_1);

        ItemNotAvailableException ex = assertThrows(ItemNotAvailableException.class,
                () -> library.borrow("F1", "B1", DAY_1));

        assertEquals("Item is already borrowed: B1", ex.getMessage());
    }

    @Test
    void borrowingForAnUnknownPatronThrows() {
        PatronNotFoundException ex = assertThrows(PatronNotFoundException.class,
                () -> library.borrow("X1", "B1", DAY_1));

        assertEquals("Patron not found: X1", ex.getMessage());
    }

    @Test
    void borrowingAnUnknownItemThrows() {
        ItemNotFoundException ex = assertThrows(ItemNotFoundException.class,
                () -> library.borrow("S1", "X9", DAY_1));

        assertEquals("Item not found: X9", ex.getMessage());
    }

    @Test
    void studentCanBorrowUpToTheLimit() {
        library.borrow("S1", "B1", DAY_1);
        library.borrow("S1", "B2", DAY_1);
        library.borrow("S1", "D1", DAY_1);

        assertEquals(3, library.getActiveLoans("S1").size());
    }

    @Test
    void studentCannotBorrowMoreThanTheLimit() {
        library.borrow("S1", "B1", DAY_1);
        library.borrow("S1", "B2", DAY_1);
        library.borrow("S1", "D1", DAY_1);

        BorrowLimitExceededException ex = assertThrows(BorrowLimitExceededException.class,
                () -> library.borrow("S1", "M1", DAY_1));

        assertEquals("Patron S1 reached the borrowing limit of 3", ex.getMessage());
    }

    @Test
    void facultyCanBorrowMoreThanAStudent() {
        library.borrow("F1", "B1", DAY_1);
        library.borrow("F1", "B2", DAY_1);
        library.borrow("F1", "D1", DAY_1);

        library.borrow("F1", "M1", DAY_1);

        assertEquals(4, library.getActiveLoans("F1").size());
    }

    @Test
    void patronWithUnpaidFineCannotBorrow() {
        library.borrow("S1", "B1", DAY_1);
        library.returnItem("B1", BOOK_DUE.plusDays(2));          // 2 days late -> 200

        UnpaidFineException ex = assertThrows(UnpaidFineException.class,
                () -> library.borrow("S1", "B2", BOOK_DUE.plusDays(2)));

        assertEquals("Patron S1 has an unpaid fine of 200 cents", ex.getMessage());
    }

    // ---------- returnItem ----------

    @Test
    void returnedItemIsAvailableAgain() {
        library.borrow("S1", "B1", DAY_1);

        library.returnItem("B1", BOOK_DUE);

        assertTrue(library.isAvailable("B1"));
    }

    @Test
    void returningOnTimeCostsNothing() {
        library.borrow("S1", "B1", DAY_1);

        int fine = library.returnItem("B1", BOOK_DUE);

        assertEquals(0, fine);
    }

    @Test
    void lateReturnChargesTheFineToThePatron() {
        library.borrow("S1", "B1", DAY_1);

        library.returnItem("B1", BOOK_DUE.plusDays(3));
        int remainingAfterPayingAll = library.payFine("S1", 300);   // 3 days x 100

        assertEquals(0, remainingAfterPayingAll);
    }

    @Test
    void returningAnItemThatIsNotBorrowedThrows() {
        ItemNotBorrowedException ex = assertThrows(ItemNotBorrowedException.class,
                () -> library.returnItem("B1", DAY_1));

        assertEquals("Item is not borrowed, cannot return: B1", ex.getMessage());
    }

    @Test
    void returningFreesASlotUnderTheLimit() {
        library.borrow("S1", "B1", DAY_1);
        library.borrow("S1", "B2", DAY_1);
        library.borrow("S1", "D1", DAY_1);
        library.returnItem("D1", DAY_1.plusDays(5));

        library.borrow("S1", "M1", DAY_1.plusDays(5));

        assertEquals(3, library.getActiveLoans("S1").size());
    }

    // ---------- calculateOverdueFine ----------

    @Test
    void overdueFineGrowsEachLateDay() {
        library.borrow("F1", "B1", DAY_1);

        int fine = library.calculateOverdueFine("B1", BOOK_DUE.plusDays(4));

        assertEquals(200, fine);                                 // faculty: 4 x 50
    }

    @Test
    void overdueFineIsZeroBeforeTheDueDate() {
        library.borrow("S1", "B1", DAY_1);

        assertEquals(0, library.calculateOverdueFine("B1", DAY_1.plusDays(10)));
    }

    @Test
    void overdueFineForAnItemThatIsNotBorrowedThrows() {
        assertThrows(ItemNotBorrowedException.class,
                () -> library.calculateOverdueFine("D1", DAY_1));
    }

    // ---------- payFine ----------

    @Test
    void payingTheWholeFineLetsThePatronBorrowAgain() {
        library.borrow("S1", "B1", DAY_1);
        library.returnItem("B1", BOOK_DUE.plusDays(2));

        library.payFine("S1", 200);
        Loan loan = library.borrow("S1", "B2", BOOK_DUE.plusDays(2));

        assertEquals("B2", loan.getItem().getId());
    }

    @Test
    void payingPartOfTheFineReturnsWhatIsStillOwed() {
        library.borrow("S1", "B1", DAY_1);
        library.returnItem("B1", BOOK_DUE.plusDays(5));          // 500 owed

        int remaining = library.payFine("S1", 200);

        assertEquals(300, remaining);
    }

    @Test
    void payingForAnUnknownPatronThrows() {
        assertThrows(PatronNotFoundException.class, () -> library.payFine("X1", 100));
    }

    @Test
    void payingWhenNothingIsOwedIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> library.payFine("S1", 100));

        assertEquals("Payment of 100 is more than the unpaid fine of 0", ex.getMessage());
    }

    // ---------- getActiveLoans ----------

    @Test
    void activeLoansContainOnlyThatPatronsOpenLoans() {
        library.borrow("S1", "B1", DAY_1);
        library.borrow("F1", "B2", DAY_1);
        library.borrow("S1", "D1", DAY_1);
        library.returnItem("D1", DAY_1.plusDays(2));

        List<Loan> loans = library.getActiveLoans("S1");

        assertEquals(1, loans.size());
        assertEquals("B1", loans.get(0).getItem().getId());
    }

    @Test
    void activeLoansListCannotBeChangedFromOutside() {
        library.borrow("S1", "B1", DAY_1);
        List<Loan> loans = library.getActiveLoans("S1");

        assertThrows(UnsupportedOperationException.class, loans::clear);
    }

    // ---------- exception hierarchy ----------

    @Test
    void everyLibraryErrorCanBeCaughtAsLibraryException() {
        LibraryException ex = assertThrows(LibraryException.class,
                () -> library.borrow("S1", "X9", DAY_1));

        assertTrue(ex instanceof ItemNotFoundException);
    }
}
