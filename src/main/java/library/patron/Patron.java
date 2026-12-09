package library.patron;

import library.exception.InvalidInputException;

import java.util.Objects;

public class Patron {

    private final String id;
    private final String name;
    private final PatronPolicy policy;
    private int unpaidFineCents;

    public Patron(String id, String name, PatronPolicy policy) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Patron id must not be empty");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Patron name must not be empty");
        }
        if (policy == null) {
            throw new InvalidInputException("Patron policy must not be null");
        }
        this.id = id;
        this.name = name;
        this.policy = policy;
    }

    public int getBorrowLimit() {
        return policy.getBorrowLimit();
    }

    public int getDailyFineCents() {
        return policy.getDailyFineCents();
    }

    public boolean hasUnpaidFine() {
        return unpaidFineCents > 0;
    }

    public void addFine(int cents) {
        if (cents < 0) {
            throw new InvalidInputException("Fine must not be negative: " + cents);
        }
        unpaidFineCents += cents;
    }

    /** Pays part or all of the unpaid fine. Returns the amount still owed. */
    public int payFine(int cents) {
        if (cents <= 0) {
            throw new InvalidInputException("Payment must be positive: " + cents);
        }
        if (cents > unpaidFineCents) {
            throw new InvalidInputException(
                    "Payment of " + cents + " is more than the unpaid fine of " + unpaidFineCents);
        }
        unpaidFineCents -= cents;
        return unpaidFineCents;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getUnpaidFineCents() {
        return unpaidFineCents;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        return id.equals(((Patron) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Patron(" + id + ", " + name + ")";
    }
}
