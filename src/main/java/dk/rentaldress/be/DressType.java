package dk.rentaldress.be;

import java.math.BigDecimal;

/**
 * This class represents a type of dress in the shop for example "Classic bridal dress".
 * The prices are stored on the dress type because they are the same for all physical
 * dresses of that type.
 * We use BigDecimal for money instead of double because double can give small
 * rounding errors when dealing with decimal amounts.
 */
public class DressType {

    private int dressTypeId;
    private String typeName;
    private BigDecimal rentalPrice;   // price per rental period from Thursday to Monday
    private BigDecimal cleaningFee;   // charged once per booking
    private BigDecimal deposit;       // refundable deposit paid by the customer

    public DressType() {
    }

    // Constructor that sets all fields at once
    public DressType(int dressTypeId, String typeName,
                     BigDecimal rentalPrice, BigDecimal cleaningFee, BigDecimal deposit) {
        this.dressTypeId = dressTypeId;
        this.typeName = typeName;
        this.rentalPrice = rentalPrice;
        this.cleaningFee = cleaningFee;
        this.deposit = deposit;
    }

    // Returns the unique database ID of this dress type
    public int getDressTypeId() {
        return dressTypeId;
    }

    // Sets the database ID of this dress type
    public void setDressTypeId(int dressTypeId) {
        this.dressTypeId = dressTypeId;
    }

    // Returns the name of this dress type
    public String getTypeName() {
        return typeName;
    }

    // Sets the name of this dress type
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    // Returns the rental price per period for this dress type
    public BigDecimal getRentalPrice() {
        return rentalPrice;
    }

    // Sets the rental price per period
    public void setRentalPrice(BigDecimal rentalPrice) {
        this.rentalPrice = rentalPrice;
    }

    // Returns the cleaning fee charged once per booking
    public BigDecimal getCleaningFee() {
        return cleaningFee;
    }

    // Sets the cleaning fee
    public void setCleaningFee(BigDecimal cleaningFee) {
        this.cleaningFee = cleaningFee;
    }

    // Returns the refundable deposit amount
    public BigDecimal getDeposit() {
        return deposit;
    }

    // Sets the deposit amount
    public void setDeposit(BigDecimal deposit) {
        this.deposit = deposit;
    }

    // Returns the type name which is what gets shown in the filter dropdown on the booking screen
    @Override
    public String toString() {
        return typeName;
    }
}