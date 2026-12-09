package library.patron;

/**
 * Strategy: the rules that depend on the patron type.
 * Patron delegates to a policy object instead of using if/else on the type.
 */
public interface PatronPolicy {

    /** Maximum number of items the patron may have borrowed at the same time. */
    int getBorrowLimit();

    /** Fine for each late day, in cents (kuruş), to avoid double rounding errors. */
    int getDailyFineCents();
}
