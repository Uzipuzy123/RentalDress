package dk.rentaldress.bll;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the RentalPeriodCalculator class.
 * These tests verify that the rental period calculations are correct meaning
 * that rentals always start on a Thursday and end on a Monday and that
 * each extra period adds exactly one week.
 * Because this class has no database or UI dependencies it can be tested on its own.
 */
class RentalPeriodCalculatorTest {

    // We use June 18 2026 as our test date because it is a known Thursday
    private static final LocalDate THURSDAY = LocalDate.of(2026, 6, 18);

    // Tests that our test date is actually a Thursday and that isValidStartDate returns true for it
    @Test
    void thursdayIsAValidStartDate() {
        assertEquals(DayOfWeek.THURSDAY, THURSDAY.getDayOfWeek(), "test fixture sanity check");
        assertTrue(RentalPeriodCalculator.isValidStartDate(THURSDAY));
    }

    // Tests that days other than Thursday are rejected as start dates
    @Test
    void nonThursdayIsNotAValidStartDate() {
        assertFalse(RentalPeriodCalculator.isValidStartDate(THURSDAY.plusDays(1))); // Friday
        assertFalse(RentalPeriodCalculator.isValidStartDate(THURSDAY.minusDays(1))); // Wednesday
    }

    // Tests that passing null as a start date does not crash the app and just returns false
    @Test
    void nullStartDateIsNotValid() {
        assertFalse(RentalPeriodCalculator.isValidStartDate(null));
    }

    // Tests that a single rental period starting on Thursday ends on the following Monday
    // June 18 (Thursday) + 1 period = June 22 (Monday)
    @Test
    void onePeriodEndsOnTheFollowingMonday() {
        LocalDate end = RentalPeriodCalculator.calculateEndDate(THURSDAY, 1);
        assertEquals(LocalDate.of(2026, 6, 22), end);
        assertEquals(DayOfWeek.MONDAY, end.getDayOfWeek());
        assertTrue(RentalPeriodCalculator.isValidEndDate(end));
    }

    // Tests that two rental periods ends on the Monday a full week later
    // June 18 (Thursday) + 2 periods = June 29 (Monday)
    @Test
    void twoPeriodsEndOnTheMondayAWeekLater() {
        LocalDate end = RentalPeriodCalculator.calculateEndDate(THURSDAY, 2);
        assertEquals(LocalDate.of(2026, 6, 29), end);
        assertEquals(DayOfWeek.MONDAY, end.getDayOfWeek());
    }

    // Tests that no matter how many periods are booked the end date always lands on a Monday
    @Test
    void anyNumberOfPeriodsStillEndsOnAMonday() {
        for (int periods = 1; periods <= 12; periods++) {
            LocalDate end = RentalPeriodCalculator.calculateEndDate(THURSDAY, periods);
            assertEquals(DayOfWeek.MONDAY, end.getDayOfWeek(),
                    "end date should be a Monday for " + periods + " period(s)");
        }
    }

    // Tests that trying to start a rental on a day that is not a Thursday throws an error
    @Test
    void startDateThatIsNotAThursdayIsRejected() {
        LocalDate friday = THURSDAY.plusDays(1);
        assertThrows(IllegalArgumentException.class,
                () -> RentalPeriodCalculator.calculateEndDate(friday, 1));
    }

    // Tests that zero or negative number of periods throws an error
    // a rental must have at least one period
    @Test
    void zeroOrNegativePeriodsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> RentalPeriodCalculator.calculateEndDate(THURSDAY, 0));
        assertThrows(IllegalArgumentException.class,
                () -> RentalPeriodCalculator.calculateEndDate(THURSDAY, -3));
    }
}