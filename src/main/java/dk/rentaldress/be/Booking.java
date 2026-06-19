package dk.rentaldress.be;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * This class represents a booking of one dress by one customer for one or more rental periods.
 * The prices are copied from the dress at the time of booking so that future price
 * changes do not affect bookings that have already been made.
 * It also stores some dress and customer info directly so the tables can display
 * everything without needing to look up extra data.
 */
public class Booking {

    private int bookingId;
    private LocalDate startDate;       // always a Thursday
    private LocalDate endDate;         // always a Monday
    private int numberOfPeriods;
    private BigDecimal rentalPrice;    // price per period
    private BigDecimal cleaningFee;
    private BigDecimal deposit;
    private boolean depositPaid;
    private BookingStatus status;      // current status of the booking

    // Dress info stored directly on the booking for easy display in tables
    private int dressId;
    private String dressBarcode;
    private String dressTypeName;
    private int dressSize;
    private String dressColor;

    // Customer info stored directly on the booking for easy display in tables
    private int customerId;
    private String customerName;
    private String customerPhone;

    public Booking() {
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getNumberOfPeriods() {
        return numberOfPeriods;
    }

    public void setNumberOfPeriods(int numberOfPeriods) {
        this.numberOfPeriods = numberOfPeriods;
    }

    public BigDecimal getRentalPrice() {
        return rentalPrice;
    }

    public void setRentalPrice(BigDecimal rentalPrice) {
        this.rentalPrice = rentalPrice;
    }

    public BigDecimal getCleaningFee() {
        return cleaningFee;
    }

    public void setCleaningFee(BigDecimal cleaningFee) {
        this.cleaningFee = cleaningFee;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public void setDeposit(BigDecimal deposit) {
        this.deposit = deposit;
    }

    public boolean isDepositPaid() {
        return depositPaid;
    }

    public void setDepositPaid(boolean depositPaid) {
        this.depositPaid = depositPaid;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public int getDressId() {
        return dressId;
    }

    public void setDressId(int dressId) {
        this.dressId = dressId;
    }

    public String getDressBarcode() {
        return dressBarcode;
    }

    public void setDressBarcode(String dressBarcode) {
        this.dressBarcode = dressBarcode;
    }

    public String getDressTypeName() {
        return dressTypeName;
    }

    public void setDressTypeName(String dressTypeName) {
        this.dressTypeName = dressTypeName;
    }

    public int getDressSize() {
        return dressSize;
    }

    public void setDressSize(int dressSize) {
        this.dressSize = dressSize;
    }

    public String getDressColor() {
        return dressColor;
    }

    public void setDressColor(String dressColor) {
        this.dressColor = dressColor;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    /**
     * Calculates the rental subtotal which is the price per period multiplied by
     * the number of periods. The cleaning fee and deposit are not included here.
     */
    public BigDecimal getRentalSubtotal() {
        if (rentalPrice == null) {
            return BigDecimal.ZERO;
        }
        return rentalPrice.multiply(BigDecimal.valueOf(numberOfPeriods));
    }

    /**
     * Calculates the grand total shown on the last screen of the booking wizard.
     * This includes the rental subtotal plus the cleaning fee plus the deposit.
     */
    public BigDecimal getTotalIncludingDeposit() {
        BigDecimal total = getRentalSubtotal();
        if (cleaningFee != null) {
            total = total.add(cleaningFee);
        }
        if (deposit != null) {
            total = total.add(deposit);
        }
        return total;
    }

    // Returns a short label for the dress used in tables for example "Cocktail dress - Black (#CD-0008)"
    public String getDressLabel() {
        return dressTypeName + " - " + dressColor + " (#" + dressBarcode + ")";
    }
}