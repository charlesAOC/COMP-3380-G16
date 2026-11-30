package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;

/**
 * ConstructorActiveDrivers
 * current drivers racing for a constructor
 */
public class ConstructorActiveDrivers extends Query {

    /**
     * get active drivers for a constructor
     * args - constructorId
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String iD = args[0].trim();

        String str = """
                SELECT DISTINCT CONCAT(d.forename, ' ', d.surname) AS full_name
                FROM     %s AS c
                         INNER JOIN
                         %s AS re
                         ON c.constructorId = re.constructorId
                         INNER JOIN
                         %s AS d
                         ON re.driverId = d.driverId
                         INNER JOIN
                         %s AS ra
                         ON ra.raceId = re.raceId
                WHERE    c.constructorId = ?
                AND ra.[year] = 2024;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT, Table.DRIVER, Table.RACE);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(iD));

            ResultSet rs = stmt.executeQuery();

            stmt.setInt(1, Integer.parseInt(iD));

            // count number of drivers
            int count = 0;

            // get the result | set constructor bio info
            while (rs.next()) {
                Printer.PrintBioRow("Current Driver " + ++count, rs.getString(1));
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
