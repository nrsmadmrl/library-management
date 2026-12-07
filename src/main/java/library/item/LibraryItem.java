package library.item;

import library.exception.InvalidInputException;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Base class for everything the library lends.
 * Each subclass decides its own loan period (Open/Closed: a new item type
 * is a new subclass, no existing code changes).
 */
public abstract class LibraryItem {

    private final String id;
    private final String title;

    protected LibraryItem(String id, String title) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Item id must not be empty");
        }
        if (title == null || title.isBlank()) {
            throw new InvalidInputException("Item title must not be empty");
        }
        this.id = id;
        this.title = title;
    }

    /** How many days this kind of item can be borrowed. */
    public abstract int getLoanPeriodDays();

    /** The date the item must be returned, counted from the borrow date. */
    public LocalDate calculateDueDate(LocalDate borrowDate) {
        if (borrowDate == null) {
            throw new InvalidInputException("Borrow date must not be null");
        }
        return borrowDate.plusDays(getLoanPeriodDays());
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    // Two items are the same item if they have the same id.
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        LibraryItem item = (LibraryItem) other;
        return id.equals(item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" + id + ", " + title + ")";
    }
}
