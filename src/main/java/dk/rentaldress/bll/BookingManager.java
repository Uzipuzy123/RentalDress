package dk.rentaldress.bll;

import dk.rentaldress.be.Booking;
import dk.rentaldress.be.Dress;
import dk.rentaldress.dal.BookingDAO;
import dk.rentaldress.dal.IBookingDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * This class contains the business logic for bookings.
 * It validates all the rules before sending anything to the database.
 * The steps for creating a booking are:
 * 1. Check the dress is available to book
 * 2. Check a customer has been selected
 * 3. Validate the start date and calculate the end date
 * 4. Copy the current prices from the dress onto the booking
 * 5. Send the booking to the DAO to be saved in the database
 */
public class BookingManager {

    private final IBookingDAO bookingDAO;

    // Default constructor creates a real BookingDAO for normal use
    public BookingManager() {
        this(new BookingDAO());
    }

    // This constructor allows a different DAO to be passed in, useful for testing
    public BookingManager(IBookingDAO bookingDAO) {
        this.bookingDAO = bookingDAO;
    }

    /**
     * Validates and creates a new booking.
     * Checks all business rules before saving to the database.
     */
    public Booking createBooking(Dress dress, int customerId,
                                 LocalDate startDate, int numberOfPeriods,
                                 boolean depositPaid) throws SQLException {

        // Make sure a dress has been selected
        if (dress == null) {
            throw new IllegalArgumentException("Please select a dress first.");
        }

        // Make sure the dress is available to book
        if (!dress.isBookable()) {
            throw new IllegalArgumentException(
                    "This dress cannot be booked because its status is "
                            + dress.getStatus().getDisplayName() + ".");
        }

        // Make sure a customer has been selected
        if (customerId <= 0) {
            throw new IllegalArgumentException("Please choose an existing customer first.");
        }

        // Validate the start date and calculate when the rental ends
        // This also throws an error if the start date is not a Thursday
        LocalDate endDate = RentalPeriodCalculator.calculateEndDate(startDate, numberOfPeriods);

        // Build the booking object with all the required information
        Booking booking = new Booking();
        booking.setDressId(dress.getDressId());
        booking.setCustomerId(customerId);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setNumberOfPeriods(numberOfPeriods);

        // Copy the current prices from the dress onto the booking so that
        // future price changes don't affect this booking
        booking.setRentalPrice(dress.getRentalPrice());
        booking.setCleaningFee(dress.getCleaningFee());
        booking.setDeposit(dress.getDeposit());
        booking.setDepositPaid(depositPaid);

        // Send the booking to the DAO to be saved in the database
        return bookingDAO.createBooking(booking);
    }

    /**
     * Registers that a customer has returned a dress.
     * The database updates the booking to RETURNED and the dress to CLEANING.
     */
    public void registerReturn(int bookingId) throws SQLException {
        // Make sure a valid booking has been selected
        if (bookingId <= 0) {
            throw new IllegalArgumentException("Please select a booking to return.");
        }
        bookingDAO.registerReturn(bookingId);
    }

    // Returns all bookings that are currently active (not yet returned)
    public List<Booking> getActiveBookings() throws SQLException {
        return bookingDAO.getActiveBookings();
    }

    // Returns every booking in the database regardless of status
    public List<Booking> getAllBookings() throws SQLException {
        return bookingDAO.getAllBookings();
    }
}