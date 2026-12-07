package library.item;

public class Dvd extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 7;

    public Dvd(String id, String title) {
        super(id, title);
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }
}
