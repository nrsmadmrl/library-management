package library.repository;

import library.item.LibraryItem;

/** Where items are stored. Library depends on this interface, not on a concrete storage (DIP). */
public interface ItemRepository {

    void add(LibraryItem item);

    LibraryItem findById(String id);

    boolean contains(String id);
}
