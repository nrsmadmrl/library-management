package library.exception;

public class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String patronId, int limit) {
        super("Patron " + patronId + " reached the borrowing limit of " + limit);
    }
}
