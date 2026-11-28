package library.exception;

public class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(String itemId) {
        super("Item not found: " + itemId);
    }
}
