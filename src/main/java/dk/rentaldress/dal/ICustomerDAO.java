package dk.rentaldress.dal;

import dk.rentaldress.be.Customer;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface that defines all the database operations we need for customers.
 * The business logic layer uses this interface instead of talking directly
 * to CustomerDAO, which keeps the layers loosely coupled and makes the code
 * easier to maintain and test.
 */
public interface ICustomerDAO {

    /**
     * Returns a list of all customers in the database, ordered by name.
     */
    List<Customer> getAllCustomers() throws SQLException;

    /**
     * Searches for customers whose name or phone number contains the search term.
     * Returns all matches as a list.
     */
    List<Customer> searchCustomers(String searchTerm) throws SQLException;

    /**
     * Creates a new customer in the database.
     * Returns the same customer object but with the new database ID filled in.
     */
    Customer createCustomer(Customer customer) throws SQLException;
}