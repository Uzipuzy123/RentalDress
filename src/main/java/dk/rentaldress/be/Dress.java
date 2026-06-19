package dk.rentaldress.be;

import java.math.BigDecimal;

/**
 * This class represents a physical dress in the shop's inventory.
 * It stores all the information about a dress including its type name and prices
 * directly on this object so the UI tables can display everything without needing extra lookups.
 */
public class Dress {

    private int dressId;
    private String barcode;          // unique identifier for the dress for example BK-0042
    private String typeName;         // the name of the dress type
    private int size;                // dress size for example 38
    private String color;            // dress color for example White
    private DressStatus status;      // current status of the dress
    private int timesRented;         // how many times this dress has been rented so far
    private int maxRentals;          // the maximum number of times this dress can be rented

    // Prices copied from the dress type and used when creating a booking
    private BigDecimal rentalPrice;
    private BigDecimal cleaningFee;
    private BigDecimal deposit;

    public Dress() {
    }

    // Returns the unique database ID of this dress
    public int getDressId() {
        return dressId;
    }

    // Sets the database ID of this dress
    public void setDressId(int dressId) {
        this.dressId = dressId;
    }

    // Returns the barcode of this dress
    public String getBarcode() {
        return barcode;
    }

    // Sets the barcode of this dress
    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    // Returns the dress type name for example "Classic bridal dress"
    public String getTypeName() {
        return typeName;
    }

    // Sets the dress type name
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    // Returns the size of the dress
    public int getSize() {
        return size;
    }

    // Sets the size of the dress
    public void setSize(int size) {
        this.size = size;
    }

    // Returns the color of the dress
    public String getColor() {
        return color;
    }

    // Sets the color of the dress
    public void setColor(String color) {
        this.color = color;
    }

    // Returns the current status of the dress for example AVAILABLE or RENTED
    public DressStatus getStatus() {
        return status;
    }

    // Sets the current status of the dress
    public void setStatus(DressStatus status) {
        this.status = status;
    }

    // Returns how many times this dress has been rented so far
    public int getTimesRented() {
        return timesRented;
    }

    // Sets how many times this dress has been rented
    public void setTimesRented(int timesRented) {
        this.timesRented = timesRented;
    }

    // Returns the maximum number of times this dress can be rented before it is retired
    public int getMaxRentals() {
        return maxRentals;
    }

    // Sets the maximum number of rentals allowed for this dress
    public void setMaxRentals(int maxRentals) {
        this.maxRentals = maxRentals;
    }

    // Returns the rental price per period for this dress
    public BigDecimal getRentalPrice() {
        return rentalPrice;
    }

    // Sets the rental price per period
    public void setRentalPrice(BigDecimal rentalPrice) {
        this.rentalPrice = rentalPrice;
    }

    // Returns the cleaning fee for this dress
    public BigDecimal getCleaningFee() {
        return cleaningFee;
    }

    // Sets the cleaning fee for this dress
    public void setCleaningFee(BigDecimal cleaningFee) {
        this.cleaningFee = cleaningFee;
    }

    // Returns the deposit amount for this dress
    public BigDecimal getDeposit() {
        return deposit;
    }

    // Sets the deposit amount for this dress
    public void setDeposit(BigDecimal deposit) {
        this.deposit = deposit;
    }

    // Returns true only if the dress is AVAILABLE which means it can be selected in the booking wizard
    public boolean isBookable() {
        return status != null && status.isBookable();
    }

    // Returns a text showing how many times the dress has been rented for example "Rented 4/15 times"
    public String getRentalCountText() {
        return "Rented " + timesRented + "/" + maxRentals + " times";
    }

    // Returns a short label for the dress used in tables for example "Classic bridal dress - White (#BK-0042)"
    public String getDisplayLabel() {
        return typeName + " - " + color + " (#" + barcode + ")";
    }
}