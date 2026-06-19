package dk.rentaldress.be;

/**
 * This enum represents the possible states a booking can be in.
 * ACTIVE means the dress is currently out with the customer.
 * RETURNED means the dress has been brought back and sent to cleaning.
 * CANCELLED means the booking was cancelled before it started.
 * Each status has a code which is stored in the database and a display name
 * which is shown in the UI.
 */
public enum BookingStatus {

    ACTIVE("ACTIVE", "Active"),
    RETURNED("RETURNED", "Returned"),
    CANCELLED("CANCELLED", "Cancelled");

    private final String code;
    private final String displayName;

    BookingStatus(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Finds the matching BookingStatus for a given code from the database.
     * Throws an error if the code is not recognised.
     */
    public static BookingStatus fromCode(String code) {
        for (BookingStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown booking status code: " + code);
    }

    // Only a booking that is ACTIVE can be returned
    public boolean isReturnable() {
        return this == ACTIVE;
    }
}