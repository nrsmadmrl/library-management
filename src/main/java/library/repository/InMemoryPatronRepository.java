package library.repository;

import library.exception.DuplicateEntryException;
import library.exception.PatronNotFoundException;
import library.patron.Patron;

import java.util.HashMap;
import java.util.Map;

public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> patrons = new HashMap<>();

    @Override
    public void add(Patron patron) {
        if (patrons.containsKey(patron.getId())) {
            throw new DuplicateEntryException(patron.getId());
        }
        patrons.put(patron.getId(), patron);
    }

    @Override
    public Patron findById(String id) {
        Patron patron = patrons.get(id);
        if (patron == null) {
            throw new PatronNotFoundException(id);
        }
        return patron;
    }

    @Override
    public boolean contains(String id) {
        return patrons.containsKey(id);
    }
}
