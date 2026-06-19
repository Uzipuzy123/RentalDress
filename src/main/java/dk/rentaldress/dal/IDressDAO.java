package dk.rentaldress.dal;

import dk.rentaldress.be.Dress;
import dk.rentaldress.be.DressType;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface that defines all the database operations we need for dresses and dress types.
 * The actual implementation is in DressDAO.
 */
public interface IDressDAO {

    /**
     * Searches for dresses that are currently AVAILABLE to rent.
     * Each filter is optional - passing null means we don't filter on that field.
     * For example, passing null for size returns dresses of all sizes.
     */
    List<Dress> searchAvailableDresses(String designType, Integer size, String color)
            throws SQLException;

    /**
     * Returns every dress in the database regardless of their current status.
     * Used by the Overview tab to show the full list of dresses.
     */
    List<Dress> getAllDresses() throws SQLException;

    /**
     * Returns all dress types from the database.
     * Used to populate the type filter dropdown on the booking screen.
     */
    List<DressType> getDressTypes() throws SQLException;

    /**
     * Marks a dress as cleaned, moving its status from CLEANING back to AVAILABLE.
     * Called after a returned dress has been cleaned and is ready to rent again.
     */
    void completeCleaning(int dressId) throws SQLException;
}