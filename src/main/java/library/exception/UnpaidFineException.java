package library.exception;

public class UnpaidFineException extends LibraryException {
    public UnpaidFineException(String patronId, int unpaidCents) {
        super("Patron " + patronId + " has an unpaid fine of " + unpaidCents + " cents");
    }
}
