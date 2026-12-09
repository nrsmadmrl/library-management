package library.patron;

public class FacultyPolicy implements PatronPolicy {

    private static final int BORROW_LIMIT = 10;
    private static final int DAILY_FINE_CENTS = 50;    // 0.50 TL per day

    @Override
    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    @Override
    public int getDailyFineCents() {
        return DAILY_FINE_CENTS;
    }
}
