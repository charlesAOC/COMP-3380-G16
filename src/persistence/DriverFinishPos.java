package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.TableName;
import logic.util.Strings;
import ui.Printer;
import ui.Prompter;
import ui.util.TabData;

/**
 * DriverFinishPos
 * total count of each time a driver finished in each position. sorted by
 * position asc
 */
public class DriverFinishPos extends Query {

    /**
     * Get the total number of times a driver finished in each position
     * 
     * args - [driverId, position]
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String driverId = args[0].trim();

        // handle invalid inputs
        if (!Strings.IsValidCell(driverId)) {
            System.out.println("Please pass a valid driverId, Search for driver id with 'search'...");
            return;
        }

        String str = """
                SELECT   d.driverId,
                         r.position,
                         COUNT(*)     AS finishes
                FROM     %s AS d
                         INNER JOIN
                         %s AS r
                         ON d.driverId = r.driverId
                WHERE    d.driverId = ?
                GROUP BY d.driverId, r.position
                ORDER BY r.position;""".formatted(table(TableName.DRIVER), table(TableName.RESULT));

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(driverId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("position", 10),
                    new TabData("finishes", 10)
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching drivers finish position data with driverId:'%s'".formatted(driverId));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getInt(2) + "",
                        rs.getInt(3) + ""
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found drivers finish position data with driverId:'%s'".formatted(driverId));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
