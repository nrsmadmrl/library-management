package library.repository;

import library.exception.DuplicateEntryException;
import library.exception.ItemNotFoundException;
import library.item.LibraryItem;

import java.util.HashMap;
import java.util.Map;

public class InMemoryItemRepository implements ItemRepository {

    private final Map<String, LibraryItem> items = new HashMap<>();

    @Override
    public void add(LibraryItem item) {
        if (items.containsKey(item.getId())) {
            throw new DuplicateEntryException(item.getId());
        }
        items.put(item.getId(), item);
    }

    @Override
    public LibraryItem findById(String id) {
        LibraryItem item = items.get(id);
        if (item == null) {
            throw new ItemNotFoundException(id);
        }
        return item;
    }

    @Override
    public boolean contains(String id) {
        return items.containsKey(id);
    }
}
