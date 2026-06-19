package dk.rentaldress.bll;

import dk.rentaldress.be.Dress;
import dk.rentaldress.be.DressType;
import dk.rentaldress.dal.DressDAO;
import dk.rentaldress.dal.IDressDAO;

import java.sql.SQLException;
import java.util.List;

/**
 * This class contains the business logic for dresses.
 * The UI talks to this manager instead of directly to the DAO.
 */
public class DressManager {

    private final IDressDAO dressDAO;

    // Default constructor used by the application
    public DressManager() {
        this(new DressDAO());
    }

    // This constructor allows a different DAO to be passed in, useful for testing
    public DressManager(IDressDAO dressDAO) {
        this.dressDAO = dressDAO;
    }

    /**
     * Searches for dresses that are currently AVAILABLE to rent.
     * If a filter is blank or null, it is ignored so all values are returned for that field.
     */
    public List<Dress> searchAvailableDresses(String designType, Integer size, String color)
            throws SQLException {
        // Convert blank strings to null so the DAO knows not to filter on that field
        String type = (designType == null || designType.isBlank()) ? null : designType;
        String col = (color == null || color.isBlank()) ? null : color;
        return dressDAO.searchAvailableDresses(type, size, col);
    }

    // Returns every dress in the database regardless of status
    public List<Dress> getAllDresses() throws SQLException {
        return dressDAO.getAllDresses();
    }

    // Returns all dress types, used to populate the filter dropdown on the booking screen
    public List<DressType> getDressTypes() throws SQLException {
        return dressDAO.getDressTypes();
    }

    /**
     * Marks a dress as cleaned so it becomes AVAILABLE again.
     * The database checks that the dress is actually in CLEANING status before updating it.
     */
    public void completeCleaning(int dressId) throws SQLException {
        dressDAO.completeCleaning(dressId);
    }
}