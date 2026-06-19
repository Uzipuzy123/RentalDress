package dk.rentaldress.dal;

import dk.rentaldress.be.Customer;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * This class handles all database operations for customers.
 * It implements the ICustomerDAO interface, meaning it must provide
 * the actual database logic for all customer-related methods.
 */
public class CustomerDAO implements ICustomerDAO {

    /**
     * Retrieves all customers from the database.
     * Calls the stored procedure usp_GetAllCustomers and returns
     * every customer as a list.
     */
    @Override
    public List<Customer> getAllCustomers() throws SQLException {
        // Create an empty list to hold the customers we get back
        List<Customer> customers = new ArrayList<>();

        // The SQL call to our stored procedure
        String sql = "{call usp_GetAllCustomers}";

        // Open a connection and execute the stored procedure
        // try-with-resources makes sure the connection is always closed after
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            // Loop through each row in the result and convert it to a Customer object
            while (rs.next()) {
                customers.add(mapRow(rs));
            }
        }
        // Return the completed list of customers
        return customers;
    }

    /**
     * Searches for customers by name or phone number.
     * Passes the search term to the stored procedure and returns all matches.
     */
    @Override
    public List<Customer> searchCustomers(String searchTerm) throws SQLException {
        // Create an empty list to store the search results
        List<Customer> customers = new ArrayList<>();

        // The stored procedure takes one input parameter: the search term
        String sql = "{call usp_SearchCustomers(?)}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            // Pass the search term as the first parameter
            stmt.setString(1, searchTerm);

            // Execute and loop through the results
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRow(rs));
                }
            }
        }
        return customers;
    }

    /**
     * Creates a new customer in the database.
     * Sends the customer's details to the stored procedure, which inserts
     * the record and returns the new customer's ID.
     */
    @Override
    public Customer createCustomer(Customer customer) throws SQLException {
        // The stored procedure takes 3 input parameters and 1 output parameter
        String sql = "{call usp_CreateCustomer(?, ?, ?, ?)}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            // Set the customer's name as the first parameter
            stmt.setString(1, customer.getName());

            // Set the customer's phone number as the second parameter
            stmt.setString(2, customer.getPhone());

            // Email is optional - if it is empty or missing we send NULL to the database
            if (customer.getEmail() == null || customer.getEmail().isBlank()) {
                stmt.setNull(3, Types.NVARCHAR);
            } else {
                // Otherwise send the actual email address
                stmt.setString(3, customer.getEmail());
            }

            // Register the 4th parameter as an OUTPUT parameter so we can read
            // the new ID that the stored procedure sends back
            stmt.registerOutParameter(4, Types.INTEGER);

            // Execute the stored procedure
            stmt.execute();

            // Read the new ID from the output parameter and store it on the customer object
            customer.setCustomerId(stmt.getInt(4));

            // Return the customer object, now updated with its new database ID
            return customer;
        }
    }

    /**
     * Helper method that converts a single row from the database result
     * into a Customer object we can use in the rest of the application.
     */
    private Customer mapRow(ResultSet rs) throws SQLException {
        // Create a new empty Customer object
        Customer c = new Customer();

        // Fill in each field from the corresponding database column
        c.setCustomerId(rs.getInt("CustomerId"));
        c.setName(rs.getString("Name"));
        c.setPhone(rs.getString("Phone"));
        c.setEmail(rs.getString("Email"));

        // Return the fully populated Customer object
        return c;
    }
}