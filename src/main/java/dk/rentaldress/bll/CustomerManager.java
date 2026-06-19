package dk.rentaldress.bll;

import dk.rentaldress.be.Customer;
import dk.rentaldress.dal.CustomerDAO;
import dk.rentaldress.dal.ICustomerDAO;

import java.sql.SQLException;
import java.util.List;

/**
 * This class contains the business logic for customers.
 * The UI always talks to this manager instead of directly to the DAO.
 * This keeps the UI clean and puts all the validation in one place.
 */
public class CustomerManager {

    private final ICustomerDAO customerDAO;

    // Default constructor used by the application
    public CustomerManager() {
        this(new CustomerDAO());
    }

    // This constructor allows a different DAO to be passed in, useful for testing
    public CustomerManager(ICustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    // Returns all customers from the database
    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    /**
     * Searches for customers by name or phone number.
     * If the search term is blank, we return all customers instead of nothing,
     * which is more user friendly.
     */
    public List<Customer> searchCustomers(String searchTerm) throws SQLException {
        if (searchTerm == null || searchTerm.isBlank()) {
            return customerDAO.getAllCustomers();
        }
        return customerDAO.searchCustomers(searchTerm.trim());
    }

    /**
     * Validates the input and creates a new customer in the database.
     * Name and phone are required, email is optional.
     */
    public Customer createCustomer(String name, String phone, String email) throws SQLException {
        // Make sure a name was entered
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        // Make sure a phone number was entered
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Customer phone number is required.");
        }

        // Build the customer object with the validated input
        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setPhone(phone.trim());

        // Email is optional so we allow it to be null
        customer.setEmail(email == null ? null : email.trim());

        // Send the customer to the DAO to be saved in the database
        return customerDAO.createCustomer(customer);
    }
}