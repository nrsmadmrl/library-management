package library.exception;

public class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String itemId) {
        super("Item is already borrowed: " + itemId);
    }
}
