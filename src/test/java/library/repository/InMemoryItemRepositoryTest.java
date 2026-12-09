package library.repository;

import library.exception.DuplicateEntryException;
import library.exception.ItemNotFoundException;
import library.item.Book;
import library.item.LibraryItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryItemRepositoryTest {

    private final ItemRepository repository = new InMemoryItemRepository();

    @Test
    void addedItemCanBeFoundById() {
        LibraryItem book = new Book("B1", "Clean Code");

        repository.add(book);

        assertSame(book, repository.findById("B1"));
    }

    @Test
    void addingTheSameIdTwiceThrows() {
        repository.add(new Book("B1", "Clean Code"));

        DuplicateEntryException ex = assertThrows(DuplicateEntryException.class,
                () -> repository.add(new Book("B1", "Another Book")));

        assertEquals("An entry with this id already exists: B1", ex.getMessage());
    }

    @Test
    void findingAMissingItemThrows() {
        ItemNotFoundException ex = assertThrows(ItemNotFoundException.class,
                () -> repository.findById("X9"));

        assertEquals("Item not found: X9", ex.getMessage());
    }

    @Test
    void containsIsTrueOnlyForAddedItems() {
        repository.add(new Book("B1", "Clean Code"));

        assertTrue(repository.contains("B1"));
        assertFalse(repository.contains("B2"));
    }
}
