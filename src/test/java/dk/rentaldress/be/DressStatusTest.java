package dk.rentaldress.be;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the DressStatus enum.
 * These tests check that the dress lifecycle works correctly meaning
 * that a dress can only move between statuses in the right order:
 * AVAILABLE -> RENTED -> CLEANING -> AVAILABLE
 * A dress can also be scrapped from AVAILABLE or CLEANING.
 */
class DressStatusTest {

    // Tests that fromCode() works regardless of whether the code is upper or lower case
    // for example "AVAILABLE" and "available" should both return the same status
    @Test
    void codeMappingIsCaseInsensitive() {
        assertEquals(DressStatus.AVAILABLE, DressStatus.fromCode("AVAILABLE"));
        assertEquals(DressStatus.CLEANING, DressStatus.fromCode("cleaning"));
        assertEquals(DressStatus.RENTED, DressStatus.fromCode("Rented"));
    }

    // Tests that fromCode() throws an error if the code is not recognised
    // this protects against invalid data coming from the database
    @Test
    void unknownCodeThrows() {
        assertThrows(IllegalArgumentException.class, () -> DressStatus.fromCode("NOPE"));
        assertThrows(IllegalArgumentException.class, () -> DressStatus.fromCode(null));
    }

    // Tests that only a dress with status AVAILABLE can be selected in the booking wizard
    // all other statuses should return false for isBookable()
    @Test
    void onlyAvailableDressesAreBookable() {
        assertTrue(DressStatus.AVAILABLE.isBookable());
        assertFalse(DressStatus.RENTED.isBookable());
        assertFalse(DressStatus.CLEANING.isBookable());
        assertFalse(DressStatus.SCRAPPED.isBookable());
    }

    // Tests that the allowed status transitions work correctly
    // a dress should be able to go from AVAILABLE to RENTED when booked
    // then from RENTED to CLEANING when returned and then back to AVAILABLE when cleaned
    @Test
    void lifecycleTransitionsAreAllowed() {
        assertTrue(DressStatus.AVAILABLE.canTransitionTo(DressStatus.RENTED));   // dress is booked
        assertTrue(DressStatus.RENTED.canTransitionTo(DressStatus.CLEANING));    // dress is returned
        assertTrue(DressStatus.CLEANING.canTransitionTo(DressStatus.AVAILABLE)); // dress is cleaned
    }

    // Tests that illegal status transitions are correctly rejected
    // for example a rented dress should not be able to jump straight back to AVAILABLE
    @Test
    void illegalTransitionsAreRejected() {
        assertFalse(DressStatus.AVAILABLE.canTransitionTo(DressStatus.CLEANING));
        assertFalse(DressStatus.RENTED.canTransitionTo(DressStatus.AVAILABLE));
        assertFalse(DressStatus.CLEANING.canTransitionTo(DressStatus.RENTED));
        assertFalse(DressStatus.SCRAPPED.canTransitionTo(DressStatus.AVAILABLE));
    }

    // Tests that a dress can be scrapped from either AVAILABLE or CLEANING status
    // scrapping means the dress is permanently taken out of service
    @Test
    void scrappingIsAllowedFromAvailableOrCleaning() {
        assertTrue(DressStatus.AVAILABLE.canTransitionTo(DressStatus.SCRAPPED));
        assertTrue(DressStatus.CLEANING.canTransitionTo(DressStatus.SCRAPPED));
    }
}