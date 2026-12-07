package library.item;

public class Book extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 21;

    public Book(String id, String title) {
        super(id, title);
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }
}
