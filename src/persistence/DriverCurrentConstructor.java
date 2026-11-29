package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.TableName;
import logic.util.Strings;
import ui.Printer;

public class DriverCurrentConstructor extends Query {

    @Override
    public void executeQuery() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'executeQuery'");
    }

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
                                                """.formatted(table(TableName.DRIVER), table(TableName.RESULT),
                table(TableName.CONSTRUCTOR), table(TableName.RACE));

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
