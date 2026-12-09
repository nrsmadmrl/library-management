package library.patron;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PatronPolicyTest {

    @Test
    void studentCanBorrowAtMostThreeItems() {
        PatronPolicy policy = new StudentPolicy();

        assertEquals(3, policy.getBorrowLimit());
    }

    @Test
    void studentPaysOneLiraPerLateDay() {
        PatronPolicy policy = new StudentPolicy();

        assertEquals(100, policy.getDailyFineCents());
    }

    @Test
    void facultyCanBorrowAtMostTenItems() {
        PatronPolicy policy = new FacultyPolicy();

        assertEquals(10, policy.getBorrowLimit());
    }

    @Test
    void facultyPaysHalfALiraPerLateDay() {
        PatronPolicy policy = new FacultyPolicy();

        assertEquals(50, policy.getDailyFineCents());
    }
}
