package dk.rentaldress.bll;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * This class handles the rental period calculations for the shop.
 * All rentals start on a Thursday and end on a Monday.
 * One rental period is 4 days from Thursday to Monday.
 * If a customer rents for multiple periods each extra period adds one full week.
 * The formula to calculate the end date is:
 * endDate = startDate + (7 * numberOfPeriods - 3) days
 * So 1 period is 4 days and 2 periods is 11 days and so on.
 */
public final class RentalPeriodCalculator {

    // Rentals always start on a Thursday
    public static final DayOfWeek START_DAY = DayOfWeek.THURSDAY;

    // Rentals always end on a Monday
    public static final DayOfWeek END_DAY = DayOfWeek.MONDAY;

    private RentalPeriodCalculator() {
        // This class only has static methods so it should never be instantiated
    }

    /**
     * Checks if the given date is a Thursday which is the only valid start day for a rental.
     */
    public static boolean isValidStartDate(LocalDate date) {
        return date != null && date.getDayOfWeek() == START_DAY;
    }

    /**
     * Calculates the end date based on the start date and number of periods.
     * Throws an error if the start date is not a Thursday or the number of periods is less than 1.
     */
    public static LocalDate calculateEndDate(LocalDate startDate, int numberOfPeriods) {
        // Start date has to be a Thursday otherwise we throw an error
        if (!isValidStartDate(startDate)) {
            throw new IllegalArgumentException(
                    "The start date must be a Thursday, but was: " + startDate);
        }

        // There has to be at least one rental period
        if (numberOfPeriods < 1) {
            throw new IllegalArgumentException(
                    "Number of periods must be at least 1, but was: " + numberOfPeriods);
        }

        // Use the formula to work out when the rental ends
        return startDate.plusDays(7L * numberOfPeriods - 3L);
    }

    /**
     * Checks if the given date is a Monday which is the only valid end day for a rental.
     */
    public static boolean isValidEndDate(LocalDate date) {
        return date != null && date.getDayOfWeek() == END_DAY;
    }
}