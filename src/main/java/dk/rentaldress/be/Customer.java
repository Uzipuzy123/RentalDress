package dk.rentaldress.be;

/**
 * This class represents a customer of the shop.
 * It only holds the data from the Customer table in the database and has no logic of its own.
 */
public class Customer {

    private int customerId;
    private String name;
    private String phone;
    private String email;

    public Customer() {
    }

    public Customer(int customerId, String name, String phone, String email) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Generates a short reference number for the customer based on their ID for example #K-0042
    public String getCustomerReference() {
        return String.format("#K-%04d", customerId);
    }

    // Returns a readable label for the customer shown in search results and combo boxes
    // for example "Maria Hansen (#K-0001) - 12345678"
    @Override
    public String toString() {
        return name + " (" + getCustomerReference() + ") - " + phone;
    }
}