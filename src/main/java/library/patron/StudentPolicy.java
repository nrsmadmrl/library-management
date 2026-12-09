package library.patron;

public class StudentPolicy implements PatronPolicy {

    private static final int BORROW_LIMIT = 3;
    private static final int DAILY_FINE_CENTS = 100;   // 1.00 TL per day

    @Override
    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    @Override
    public int getDailyFineCents() {
        return DAILY_FINE_CENTS;
    }
}
