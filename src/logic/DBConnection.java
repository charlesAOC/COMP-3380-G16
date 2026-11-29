package logic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection
 * Singleton class that holds the connection to the database
 * and method to fetch that connection from anywhere in the app
 */
public class DBConnection {

    // connectionion url
    private static String ConnectionURL;

    /**
     * Factory method for initializing DB connection
     * 
     * @param connectionURL connection url
     * @return the Connection obj that was just created
     * @throws SQLException for any sql exections while creating the connection
     */
    public static Connection InitConnection(String connectionURL) throws SQLException {
        ConnectionURL = connectionURL;
        return DriverManager.getConnection(connectionURL);
    }

    // getter for connection
    public static Connection GetConnection() throws SQLException {
        return InitConnection(ConnectionURL);
    }
}
