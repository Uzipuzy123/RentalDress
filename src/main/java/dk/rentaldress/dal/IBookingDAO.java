package dk.rentaldress.dal;

import dk.rentaldress.be.Booking;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface that defines all the database operations we need for bookings.
 * The actual implementation is in BookingDAO.
 */
public interface IBookingDAO {

    /**
     * Creates a new booking in the database.
     * The stored procedure checks that the dress is available, creates the booking
     * with status ACTIVE, and updates the dress status to RENTED - all in one transaction.
     * Returns the same booking object but with the new database ID filled in.
     */
    Booking createBooking(Booking booking) throws SQLException;

    /**
     * Registers that a dress has been returned.
     * Updates the booking status to RETURNED and the dress status to CLEANING,
     * so it can be cleaned before being rented out again.
     */
    void registerReturn(int bookingId) throws SQLException;

    /**
     * Returns a list of all bookings that are currently ACTIVE.
     * These are the bookings that can still be returned by a customer.
     */
    List<Booking> getActiveBookings() throws SQLException;

    /**
     * Returns every booking in the database regardless of status.
     * Used by the Overview tab to show the full history.
     */
    List<Booking> getAllBookings() throws SQLException;
}