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
 * SelectDriverByID
 * Get Driver id, firstname, lastname, ref, dob, nationality from the driver
 * table
 */
public class SelectDriverByID extends Query {

    @Override
    public void executeQuery() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'executeQuery'");
    }

    @Override
    public void executeQuery(String... args) {

        // extract the search term
        String driverId = args[0].trim();

        // TODO: handle this
        // if no search term is passed, display the drivers column
        if (!Strings.IsValidCell(driverId)) {
            return;
        }

        String str = """
                SELECT *
                FROM   %s
                WHERE  driverId = ?;
                                                """.formatted(table(TableName.DRIVER));

        // init connection
        Connection connection = DBConnection.GetConnection();
        try (PreparedStatement statement = connection.prepareStatement(str)) {

            statement.setInt(1, Integer.parseInt(driverId));

            ResultSet res = statement.executeQuery();

            // get the result | set driver bio info
            while (res.next()) {
                Printer.PrintBioRow("driverId", res.getInt(1) + "");
                Printer.PrintBioRow("First Name", res.getString(2));
                Printer.PrintBioRow("Last Name", res.getString(3));
                Printer.PrintBioRow("Driver Ref", res.getString(4));
                Printer.PrintBioRow("Date of Birth", res.getString(5));
                Printer.PrintBioRow("Nationality", res.getString(6));
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
