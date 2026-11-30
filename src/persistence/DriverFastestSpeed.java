package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import logic.DBConnection;
import logic.Table;
import ui.util.Pagination;
import ui.util.Printer;
import ui.util.Prompter;
import ui.util.TabData;

/**
 * DriverFastestSpeed
 * Fastest speeds ever recorded &&
 * Fastest recorded speed for a driver
 */
public class DriverFastestSpeed extends Query {

    /**
     * fastest speeds ever recorded
     * 
     * @see persistence.Query#executeQuery()
     */
    @Override
    public void executeQuery() {
        String str = """
                SELECT   d.driverId,
                         d.driverRef,
                         max(r.fastestLapSpeed) AS mph
                FROM     %s AS d
                         INNER JOIN
                         %s AS r
                         ON d.driverId = r.driverId
                         INNER JOIN
                         %s AS ra
                         ON r.raceId = ra.raceId
                GROUP BY d.driverId, d.driverRef, d.driverRef
                ORDER BY mph DESC;
                """.formatted(Table.DRIVER, Table.RESULT, Table.RACE);

        Connection connection = DBConnection.GetConnection();
        try (Statement statement = connection.createStatement()) {

            ResultSet res = statement.executeQuery(str);

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("driverRef", 25),
                    new TabData("max speed", 15),
            };

            // prompt the user
            Prompter prompt = new Prompter("Searching for max speeds (mph)");

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // initialize pagination
            Pagination pagination = new Pagination(null);

            // display results
            while (res.next() && !pagination.isTerminated()) {

                String[] colValues = {
                        res.getInt(1) + "",
                        res.getString(2),
                        res.getFloat(3) + " mph",

                };

                // print output row
                Printer.PrintRow(tableData, colValues);

                // trigger pagination at page limit
                pagination.paginate(tableData, tableWidth);

            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found max speeds (mph)");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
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

        String str = """
                SELECT max(r.fastestLapSpeed) AS mph
                FROM   %s AS d
                       INNER JOIN
                       %s AS r
                       ON d.driverId = r.driverId
                WHERE  d.driverId = ?;
                """.formatted(Table.DRIVER, Table.RESULT);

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
