package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.TableName;
import logic.util.Strings;
import ui.Printer;

/**
 * DriverFastestSpeed
 * Fastest recorded speed for a driver
 */
public class DriverFastestSpeed extends Query {

    @Override
    public void executeQuery() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'executeQuery'");
    }

    /**
     * fastes recorded speed for a driver
     * args - driverId
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        // extract the search term
        String driverId = args[0].trim();

        // handle invalid inputs
        if (!Strings.IsValidCell(driverId)) {
            System.out.println("Please pass a valid driverId, Search for driver id with 'search'...");
            return;
        }

        String str = """
                SELECT max(r.fastestLapSpeed) AS mph
                FROM   %s AS d
                       INNER JOIN
                       %s AS r
                       ON d.driverId = r.driverId
                WHERE  d.driverId = ?;
                                """.formatted(table(TableName.DRIVER), table(TableName.RESULT));

        // init connection
        Connection connection = DBConnection.GetConnection();
        try (PreparedStatement statement = connection.prepareStatement(str)) {

            statement.setInt(1, Integer.parseInt(driverId));

            ResultSet res = statement.executeQuery();

            // get the result | set driver bio info
            while (res.next()) {
                Printer.PrintBioRow("Fastest Rec. Speed", res.getInt(1) + " mph");
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
