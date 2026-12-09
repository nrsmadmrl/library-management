package library.service;

import library.exception.BorrowLimitExceededException;
import library.exception.InvalidInputException;
import library.exception.ItemNotAvailableException;
import library.exception.ItemNotBorrowedException;
import library.exception.UnpaidFineException;
import library.item.LibraryItem;
import library.loan.Loan;
import library.patron.Patron;
import library.repository.ItemRepository;
import library.repository.PatronRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * The library's operations. Storage comes in through the constructor
 * (dependency injection), so tests can give it any repository.
 */
public class Library {

    private final ItemRepository items;
    private final PatronRepository patrons;
    private final List<Loan> loans = new ArrayList<>();

    public Library(ItemRepository items, PatronRepository patrons) {
        if (items == null || patrons == null) {
            throw new InvalidInputException("Repositories must not be null");
        }
        this.items = items;
        this.patrons = patrons;
    }

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new InvalidInputException("Item must not be null");
        }
        items.add(item);
    }

    public void registerPatron(Patron patron) {
        if (patron == null) {
            throw new InvalidInputException("Patron must not be null");
        }
        patrons.add(patron);
    }

    public Loan borrow(String patronId, String itemId, LocalDate date) {
        Patron patron = patrons.findById(patronId);
        LibraryItem item = items.findById(itemId);

        if (patron.hasUnpaidFine()) {
            throw new UnpaidFineException(patronId, patron.getUnpaidFineCents());
        }
        if (countActiveLoans(patron) >= patron.getBorrowLimit()) {
            throw new BorrowLimitExceededException(patronId, patron.getBorrowLimit());
        }
        if (isBorrowed(item)) {
            throw new ItemNotAvailableException(itemId);
        }

        Loan loan = new Loan(item, patron, date);
        loans.add(loan);
        return loan;
    }

    /** Returns the item and charges any overdue fine to the patron. Returns the fine in cents. */
    public int returnItem(String itemId, LocalDate date) {
        Loan loan = findActiveLoan(itemId);
        loan.markReturned(date);
        int fine = loan.calculateFine(date);
        loan.getPatron().addFine(fine);
        return fine;
    }

    /** The fine an item would have if it were returned on the given date. */
    public int calculateOverdueFine(String itemId, LocalDate asOf) {
        return findActiveLoan(itemId).calculateFine(asOf);
    }

    /** Pays part or all of a patron's fine. Returns the amount still owed. */
    public int payFine(String patronId, int cents) {
        return patrons.findById(patronId).payFine(cents);
    }

    public List<Loan> getActiveLoans(String patronId) {
        Patron patron = patrons.findById(patronId);
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.getPatron().equals(patron)) {
                result.add(loan);
            }
        }
        return List.copyOf(result);
    }

    public boolean isAvailable(String itemId) {
        return !isBorrowed(items.findById(itemId));
    }

    private Loan findActiveLoan(String itemId) {
        LibraryItem item = items.findById(itemId);
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.getItem().equals(item)) {
                return loan;
            }
        }
        throw new ItemNotBorrowedException(itemId);
    }

    private boolean isBorrowed(LibraryItem item) {
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.getItem().equals(item)) {
                return true;
            }
        }
        return false;
    }

    private int countActiveLoans(Patron patron) {
        int count = 0;
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.getPatron().equals(patron)) {
                count++;
            }
        }
        return count;
    }
}
