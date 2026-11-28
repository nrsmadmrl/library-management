package library.exception;

public class DuplicateEntryException extends LibraryException {
    public DuplicateEntryException(String id) {
        super("An entry with this id already exists: " + id);
    }
}
