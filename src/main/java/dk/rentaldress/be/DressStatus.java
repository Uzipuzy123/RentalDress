package dk.rentaldress.be;

/**
 * This enum represents the possible states a dress can be in.
 * Each status has a code which is stored in the database and a display name which is shown in the UI.
 *
 * The normal lifecycle of a dress goes like this:
 * AVAILABLE -> RENTED -> CLEANING -> AVAILABLE
 *
 * A dress can also be SCRAPPED which means it is permanently taken out of service.
 */
public enum DressStatus {

    AVAILABLE("AVAILABLE", "Available"),
    RENTED("RENTED", "Rented"),
    CLEANING("CLEANING", "Cleaning"),
    SCRAPPED("SCRAPPED", "Scrapped");

    private final String code;
    private final String displayName;

    DressStatus(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    // Returns the status code that is stored in the database
    public String getCode() {
        return code;
    }

    // Returns the human readable name shown in the UI
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Finds the matching DressStatus for a given code from the database.
     * Throws an error if the code is not recognised.
     */
    public static DressStatus fromCode(String code) {
        for (DressStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown dress status code: " + code);
    }

    /**
     * Checks whether a dress is allowed to move from its current status to the target status.
     * The database stored procedures enforce this rule as well but having it here lets
     * the UI disable buttons that would lead to an impossible transition.
     */
    public boolean canTransitionTo(DressStatus target) {
        switch (this) {
            case AVAILABLE:
                // An available dress can be rented out or scrapped
                return target == RENTED || target == SCRAPPED;
            case RENTED:
                // A rented dress can only move to cleaning when it is returned
                return target == CLEANING;
            case CLEANING:
                // A dress that has been cleaned can become available again or be scrapped
                return target == AVAILABLE || target == SCRAPPED;
            case SCRAPPED:
                // A scrapped dress can never change status again
                return false;
            default:
                return false;
        }
    }

    // Returns true only if the dress is AVAILABLE which means it can be selected in the booking wizard
    public boolean isBookable() {
        return this == AVAILABLE;
    }
}