package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;

/**
 * DriverCurrentConstructor
 * a drivers current constructor
 */
public class DriverCurrentConstructor extends Query {

    /**
     * drivers current constructor
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        // extract the search term
        String driverId = args[0].trim();

        String str = """
                SELECT   TOP (1) c.name
                FROM     %s AS d
                         INNER JOIN
                         %s AS r
                         ON d.driverId = r.driverId
                         INNER JOIN
                         %s AS c
                         ON r.constructorId = c.constructorId
                         INNER JOIN
                         %s AS ra
                         ON r.raceId = ra.raceId
                WHERE    d.driverId = ?
                ORDER BY ra.year DESC;
                """.formatted(Table.DRIVER, Table.RESULT, Table.CONSTRUCTOR, Table.RACE);

        // init connection
        Connection connection = DBConnection.GetConnection();
        try (PreparedStatement statement = connection.prepareStatement(str)) {

            statement.setInt(1, Integer.parseInt(driverId));

            ResultSet res = statement.executeQuery();

            // get the result | set driver bio info
            while (res.next()) {
                Printer.PrintBioRow("Current Constructor", res.getString(1));
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
