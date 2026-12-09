package library.repository;

import library.exception.DuplicateEntryException;
import library.exception.PatronNotFoundException;
import library.patron.Patron;
import library.patron.StudentPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPatronRepositoryTest {

    private final PatronRepository repository = new InMemoryPatronRepository();

    @Test
    void addedPatronCanBeFoundById() {
        Patron ayse = new Patron("P1", "Ayse", new StudentPolicy());

        repository.add(ayse);

        assertSame(ayse, repository.findById("P1"));
    }

    @Test
    void addingTheSameIdTwiceThrows() {
        repository.add(new Patron("P1", "Ayse", new StudentPolicy()));

        DuplicateEntryException ex = assertThrows(DuplicateEntryException.class,
                () -> repository.add(new Patron("P1", "Ali", new StudentPolicy())));

        assertEquals("An entry with this id already exists: P1", ex.getMessage());
    }

    @Test
    void findingAMissingPatronThrows() {
        PatronNotFoundException ex = assertThrows(PatronNotFoundException.class,
                () -> repository.findById("P9"));

        assertEquals("Patron not found: P9", ex.getMessage());
    }

    @Test
    void containsIsTrueOnlyForAddedPatrons() {
        repository.add(new Patron("P1", "Ayse", new StudentPolicy()));

        assertTrue(repository.contains("P1"));
        assertFalse(repository.contains("P2"));
    }
}
