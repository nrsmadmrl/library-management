package library.exception;

public class PatronNotFoundException extends LibraryException {
    public PatronNotFoundException(String patronId) {
        super("Patron not found: " + patronId);
    }
}
