package library.exception;

public class ItemNotBorrowedException extends LibraryException {
    public ItemNotBorrowedException(String itemId) {
        super("Item is not borrowed, cannot return: " + itemId);
    }
}
