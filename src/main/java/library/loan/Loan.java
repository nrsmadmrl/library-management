package library.loan;

import library.exception.InvalidInputException;
import library.exception.ItemNotBorrowedException;
import library.item.LibraryItem;
import library.patron.Patron;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One borrowing of one item by one patron.
 * The dates belong to the relationship, not to the item or the patron alone,
 * so the relationship is its own class (like Enrollment in the Week 2 lecture).
 */
public class Loan {

    private final LibraryItem item;
    private final Patron patron;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;   // stays empty until the item is returned

    public Loan(LibraryItem item, Patron patron, LocalDate borrowDate) {
        if (item == null || patron == null || borrowDate == null) {
            throw new InvalidInputException("Item, patron and borrow date are required for a loan");
        }
        this.item = item;
        this.patron = patron;
        this.borrowDate = borrowDate;
        this.dueDate = item.calculateDueDate(borrowDate);
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    /** Marks the loan as returned on the given date. */
    public void markReturned(LocalDate date) {
        if (isReturned()) {
            throw new ItemNotBorrowedException(item.getId());
        }
        checkNotBeforeBorrowDate(date);
        this.returnDate = date;
    }

    /** True if the item is still out after its due date. */
    public boolean isOverdue(LocalDate today) {
        checkNotBeforeBorrowDate(today);
        return !isReturned() && today.isAfter(dueDate);
    }

    /**
     * Number of late days. For a returned loan it is counted until the return date,
     * otherwise until the given date.
     */
    public long calculateOverdueDays(LocalDate asOf) {
        checkNotBeforeBorrowDate(asOf);
        LocalDate end = isReturned() ? returnDate : asOf;
        long days = ChronoUnit.DAYS.between(dueDate, end);
        return Math.max(0, days);
    }

    /** Fine in cents: late days times the patron's daily fine. */
    public int calculateFine(LocalDate asOf) {
        return (int) calculateOverdueDays(asOf) * patron.getDailyFineCents();
    }

    private void checkNotBeforeBorrowDate(LocalDate date) {
        if (date == null) {
            throw new InvalidInputException("Date must not be null");
        }
        if (date.isBefore(borrowDate)) {
            throw new InvalidInputException("Date " + date + " is before the borrow date " + borrowDate);
        }
    }

    public LibraryItem getItem() {
        return item;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}
