package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.TableName;
import logic.TableServices;
import logic.util.Strings;
import ui.Printer;
import ui.Prompter;
import ui.util.TabData;

/**
 * SearchDriver
 * Search the driver table for any drivers matching the query argument.
 * search both forename and surname, sort by forename
 */
public class SearchDriver extends Query {

    /**
     * Call the default select all from driver table if no argument is passed.
     * fall back operation
     * 
     * @see persistence.Query#executeQuery()
     * 
     */
    @Override
    public void executeQuery() {
        try {
            TableServices.SelectAllFrom(TableName.DRIVER);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Search driver table for any matches on the forename and surname column
     * matching the argument passed
     * 
     * args - search term
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        // extract the search term
        String searchTerm = args[0].trim();

        // if no search term is passed, display the drivers column
        if (!Strings.IsValidCell(searchTerm)) {
            executeQuery();
            return;
        }

        String str = """
                SELECT   driverId,
                         forename,
                         surname
                FROM     %s
                WHERE    forename LIKE ?
                         OR surname LIKE ?
                ORDER BY forename;
                                """.formatted(table(TableName.DRIVER));

        try (Connection connection = DBConnection.GetConnection()) {

            PreparedStatement stmt = connection.prepareStatement(str);

            // set prepared statement params
            stmt.setString(1, "%" + searchTerm + "%");
            stmt.setString(2, "%" + searchTerm + "%");

            // execute statement
            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 15),
                    new TabData("forename", 20),
                    new TabData("surname", 20)
            };

            // prompt the user
            Prompter prompt = new Prompter("Searching for drivers with '%s' in their name".formatted(searchTerm));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2),
                        rs.getString(3)
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found drivers with '%s' in their name".formatted(searchTerm));

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
