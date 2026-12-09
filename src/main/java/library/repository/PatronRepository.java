package library.repository;

import library.patron.Patron;

/** Where patrons are stored. Separate from ItemRepository so no class depends on methods it doesn't use (ISP). */
public interface PatronRepository {

    void add(Patron patron);

    Patron findById(String id);

    boolean contains(String id);
}
