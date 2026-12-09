package library.item;

import library.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemFactoryTest {

    private final ItemFactory factory = new ItemFactory();

    @Test
    void createsABookForTypeBook() {
        LibraryItem item = factory.create("BOOK", "B1", "Clean Code");

        assertTrue(item instanceof Book);
    }

    @Test
    void createsADvdForTypeDvd() {
        LibraryItem item = factory.create("DVD", "D1", "Inception");

        assertTrue(item instanceof Dvd);
    }

    @Test
    void createsAMagazineForTypeMagazine() {
        LibraryItem item = factory.create("MAGAZINE", "M1", "Bilim Teknik");

        assertTrue(item instanceof Magazine);
    }

    @Test
    void typeNameIsNotCaseSensitive() {
        LibraryItem item = factory.create(" book ", "B1", "Clean Code");

        assertTrue(item instanceof Book);
    }

    @Test
    void unknownTypeIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> factory.create("VINYL", "V1", "Abbey Road"));

        assertEquals("Unknown item type: VINYL", ex.getMessage());
    }

    @Test
    void missingTypeIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> factory.create(null, "B1", "Clean Code"));

        assertEquals("Item type must not be null", ex.getMessage());
    }
}
