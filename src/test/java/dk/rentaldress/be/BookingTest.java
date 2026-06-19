package dk.rentaldress.be;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the price calculations on the Booking class.
 * A unit test automatically checks that a specific piece of logic gives the correct result
 * so we dont have to manually click through the app every time we make a change.
 * If someone accidentally breaks the calculation later the test will immediately fail
 * and tell us exactly what went wrong.
 * We use the prices from a classic bridal dress to test with:
 * rental 800 kr per period, cleaning fee 200 kr and deposit 1500 kr.
 */
class BookingTest {

    // Helper method that creates a booking with the bridal dress prices and a given number of periods
    // This saves us from repeating the same setup code in every test
    private Booking bridalBooking(int periods) {
        Booking b = new Booking();
        b.setRentalPrice(new BigDecimal("800.00"));
        b.setCleaningFee(new BigDecimal("200.00"));
        b.setDeposit(new BigDecimal("1500.00"));
        b.setNumberOfPeriods(periods);
        return b;
    }

    // This test checks that the rental subtotal is correctly calculated as price per period times number of periods
    // 1 period should give 800 kr and 2 periods should give 1600 kr
    @Test
    void subtotalIsPricePerPeriodTimesPeriods() {
        assertEquals(0, new BigDecimal("800.00").compareTo(bridalBooking(1).getRentalSubtotal()));
        assertEquals(0, new BigDecimal("1600.00").compareTo(bridalBooking(2).getRentalSubtotal()));
    }

    // This test checks that the grand total is correct for a single period booking
    // 800 (rental) + 200 (cleaning) + 1500 (deposit) = 2500 kr
    @Test
    void totalForOnePeriodMatchesThePrototype() {
        BigDecimal total = bridalBooking(1).getTotalIncludingDeposit();
        assertEquals(0, new BigDecimal("2500.00").compareTo(total),
                "total incl. deposit for one period should be 2500 kr");
    }

    // This test checks that only the rental price is multiplied by the number of periods
    // the cleaning fee and deposit stay the same regardless of how many periods are booked
    // 2 periods: 1600 (rental) + 200 (cleaning) + 1500 (deposit) = 3300 kr
    @Test
    void onlyTheRentalIsMultipliedByPeriods() {
        BigDecimal total = bridalBooking(2).getTotalIncludingDeposit();
        assertEquals(0, new BigDecimal("3300.00").compareTo(total));
    }

    // This test checks that if no prices are set on a booking the totals return zero instead of crashing
    // This is important because we never want the app to throw a NullPointerException on missing prices
    @Test
    void nullMoneyFieldsAreTreatedAsZero() {
        Booking empty = new Booking();
        empty.setNumberOfPeriods(1);
        assertEquals(0, BigDecimal.ZERO.compareTo(empty.getRentalSubtotal()));
        assertEquals(0, BigDecimal.ZERO.compareTo(empty.getTotalIncludingDeposit()));
    }
}