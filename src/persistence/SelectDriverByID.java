package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Driver;
import logic.TableName;
import logic.util.Strings;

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
        try (Connection connection = DBConnection.GetConnection()) {

            // init prepared statement and set params
            PreparedStatement statement = connection.prepareStatement(str);
            statement.setInt(1, Integer.parseInt(driverId));

            ResultSet res = statement.executeQuery();

            // get the result | set driver bio info
            while (res.next()) {
                Driver.SetId(res.getInt(1));
                Driver.SetRef(res.getString(2));
                Driver.SetFirstName(res.getString(3));
                Driver.SetLastName(res.getString(4));
                Driver.SetDob(res.getString(5));
                Driver.SetNationality(res.getString(6));
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
