package dk.rentaldress.dal;

import dk.rentaldress.be.Booking;
import dk.rentaldress.be.BookingStatus;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link IBookingDAO}.
 */
public class BookingDAO implements IBookingDAO {

    @Override
    public Booking createBooking(Booking booking) throws SQLException {
        String sql = "{call usp_CreateBooking(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, booking.getDressId());
            stmt.setInt(2, booking.getCustomerId());
            // java.time.LocalDate -> java.sql.Date for the DATE columns.
            stmt.setDate(3, Date.valueOf(booking.getStartDate()));
            stmt.setDate(4, Date.valueOf(booking.getEndDate()));
            stmt.setInt(5, booking.getNumberOfPeriods());
            stmt.setBigDecimal(6, booking.getRentalPrice());
            stmt.setBigDecimal(7, booking.getCleaningFee());
            stmt.setBigDecimal(8, booking.getDeposit());
            stmt.setBoolean(9, booking.isDepositPaid());

            // 10th parameter is the OUTPUT parameter with the new booking id.
            stmt.registerOutParameter(10, Types.INTEGER);

            stmt.execute();

            booking.setBookingId(stmt.getInt(10));
            return booking;
        }
    }

    @Override
    public void registerReturn(int bookingId) throws SQLException {
        String sql = "{call usp_RegisterReturn(?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, bookingId);
            stmt.execute();
        }
    }

    @Override
    public List<Booking> getActiveBookings() throws SQLException {
        return queryBookings("{call usp_GetActiveBookings}");
    }

    @Override
    public List<Booking> getAllBookings() throws SQLException {
        return queryBookings("{call usp_GetAllBookings}");
    }

    /** Shared helper: both list procedures return the same columns. */
    private List<Booking> queryBookings(String sql) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
        }
        return bookings;
    }

    /**
     * Builds a {@link Booking} from the current result-set row. The column
     * names match those returned by usp_GetActiveBookings / usp_GetAllBookings.
     */
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("BookingId"));
        b.setStartDate(rs.getDate("StartDate").toLocalDate());
        b.setEndDate(rs.getDate("EndDate").toLocalDate());
        b.setNumberOfPeriods(rs.getInt("NumberOfPeriods"));
        b.setRentalPrice(rs.getBigDecimal("RentalPrice"));
        b.setCleaningFee(rs.getBigDecimal("CleaningFee"));
        b.setDeposit(rs.getBigDecimal("Deposit"));
        b.setDepositPaid(rs.getBoolean("DepositPaid"));
        b.setStatus(BookingStatus.fromCode(rs.getString("BookingStatusCode")));

        b.setDressId(rs.getInt("DressId"));
        b.setDressBarcode(rs.getString("Barcode"));
        b.setDressTypeName(rs.getString("TypeName"));
        b.setDressSize(rs.getInt("Size"));
        b.setDressColor(rs.getString("Color"));

        b.setCustomerId(rs.getInt("CustomerId"));
        b.setCustomerName(rs.getString("CustomerName"));
        b.setCustomerPhone(rs.getString("CustomerPhone"));
        return b;
    }
}
