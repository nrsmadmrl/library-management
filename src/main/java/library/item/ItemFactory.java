package library.item;

import library.exception.InvalidInputException;

/**
 * Factory: the only place that knows which class to create for a type name.
 * The rest of the code works with LibraryItem and never needs "new Book(...)".
 */
public class ItemFactory {

    public LibraryItem create(String type, String id, String title) {
        if (type == null) {
            throw new InvalidInputException("Item type must not be null");
        }
        switch (type.trim().toUpperCase()) {
            case "BOOK":
                return new Book(id, title);
            case "DVD":
                return new Dvd(id, title);
            case "MAGAZINE":
                return new Magazine(id, title);
            default:
                throw new InvalidInputException("Unknown item type: " + type);
        }
    }
}
