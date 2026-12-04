package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;
import ui.util.Prompter;
import ui.util.TabData;

/**
 * DriverFinishPos
 * total count of each time a driver finished in each position. sorted by
 * position asc. Including drivers avg for eacg position and compared with total
 * avg for all driver.
 * 
 * total avg is calculated by calculating the total times all drivers finished
 * in a position divided by the total number of drivers
 */
public class DriverFinishPos extends Query {

    /**
     * Get the total number of times a driver finished in each position
     * compared to the total average for all drivers.
     * 
     * args - [driverId]
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String driverId = args[0].trim();

        String str = """
                WITH     total_avg
                AS       (SELECT   rr.[position] AS position,
                                   CAST (count(*) AS DECIMAL (10, 2)) / (SELECT count(*)
                                                                         FROM   %1$s) AS average
                          FROM     %2$s AS rr
                          GROUP BY rr.[position])
                SELECT   t.position,
                         COUNT(r.[position]) AS finishes,
                         (CAST (count(r.[position]) AS DECIMAL (10, 2)) / (SELECT count(DISTINCT [position])
                                                                           FROM   %2$s
                                                                           WHERE  driverId = ?)) AS driver_avg,
                         t.average
                FROM     %1$s AS d
                         INNER JOIN
                         %2$s AS r
                         ON d.driverId = r.driverId
                            AND d.driverId = ?
                         RIGHT OUTER JOIN
                         total_avg AS t
                         ON r.[position] = t.[position]
                GROUP BY t.average, t.[position]
                ORDER BY t.[position];""".formatted(Table.DRIVER, Table.RESULT);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(driverId));
            stmt.setInt(2, Integer.parseInt(driverId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("position", 10),
                    new TabData("finishes", 10),
                    new TabData("personal avg", 15),
                    new TabData("total avg", 15)
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for finish position data with driverId:'%s'".formatted(driverId));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getInt(2) + "",
                        String.format("%.4f", rs.getFloat(3)),
                        String.format("%.4f", rs.getFloat(4))
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found finish position data with driverId:'%s'".formatted(driverId));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
