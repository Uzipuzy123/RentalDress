package dk.rentaldress.dal;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * This class is responsible for creating connections to the SQL Server database.
 * All connection settings like server address, port, username and password are
 * read from the db.properties file, so nothing sensitive is hardcoded in the source code.
 */
public final class DBConnection {

    // The name of the properties file that holds our database settings
    private static final String PROPERTIES_FILE = "db.properties";

    // Load the properties file once when the class is first used, and reuse it every time
    private static final Properties CONFIG = loadConfig();

    private DBConnection() {
        // Private constructor - this class should never be instantiated,
        // it only provides the static getConnection() method
    }

    /**
     * Reads the db.properties file from the classpath and loads all settings into a Properties object.
     * Throws an error if the file cannot be found or read, so we catch the problem early.
     */
    private static Properties loadConfig() {
        Properties props = new Properties();
        try (InputStream in =
                     DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {

            // If the file doesn't exist on the classpath, throw a clear error message
            if (in == null) {
                throw new IllegalStateException(
                        "Could not find " + PROPERTIES_FILE + " on the classpath. "
                                + "It should be in src/main/resources.");
            }
            // Load all the key-value pairs from the file into our Properties object
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + PROPERTIES_FILE, e);
        }
        return props;
    }

    /**
     * Builds the full JDBC connection URL using the values from db.properties.
     * The URL tells the JDBC driver exactly where to connect and how.
     */
    private static String buildUrl() {
        // Read each setting from the properties file, with sensible defaults as fallback
        String server = CONFIG.getProperty("db.server", "localhost");
        String port = CONFIG.getProperty("db.port", "1433");
        String database = CONFIG.getProperty("db.name", "RentalDress");
        String encrypt = CONFIG.getProperty("db.encrypt", "true");
        String trustCert = CONFIG.getProperty("db.trustServerCertificate", "true");
        String instance = CONFIG.getProperty("db.instance", "").trim();

        // Start building the URL with the server address
        StringBuilder url = new StringBuilder("jdbc:sqlserver://").append(server);

        // If a named instance is set (e.g. SQLEXPRESS), add it to the URL
        if (!instance.isEmpty()) {
            url.append("\\").append(instance);
        }

        // Append the port, database name, and security settings to complete the URL
        url.append(":").append(port)
                .append(";databaseName=").append(database)
                .append(";encrypt=").append(encrypt)
                .append(";trustServerCertificate=").append(trustCert);

        return url.toString();
    }

    /**
     * Opens and returns a new connection to the database.
     * The DAOs that use this method always close the connection afterwards
     * using try-with-resources, so we never leave connections open by accident.
     */
    public static Connection getConnection() throws SQLException {
        String url = buildUrl();

        // Read the username and password from the properties file
        String user = CONFIG.getProperty("db.user", "sa");
        String password = CONFIG.getProperty("db.password", "");

        // The JDBC driver registers itself automatically, so no Class.forName() call is needed
        return DriverManager.getConnection(url, user, password);
    }
}