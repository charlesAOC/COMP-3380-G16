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
 * DriverFastestLap
 * Drivers fastest laptimes for each circuit
 */
public class DriverFastestLapTime extends Query {

    /**
     * drivers fastest laptime for each circuit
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
                         c.name,
                         MIN(re.fastestLapTime) AS fastest_lap_time
                FROM     %s AS d
                         INNER JOIN
                         %s AS re
                         ON d.driverId = re.driverId
                         INNER JOIN
                         %s AS ra
                         ON re.raceId = ra.raceId
                         INNER JOIN
                         %s AS c
                         ON ra.circuitId = c.circuitId
                WHERE    d.driverId = ?
                GROUP BY d.driverId, c.circuitId, c.name;""".formatted(table(TableName.DRIVER),
                table(TableName.RESULT), table(TableName.RACE), table(TableName.CIRCUIT));

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(driverId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("circuit name", 40),
                    new TabData("fastest lap time", 18)
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching fastest lasptime for driverId:'%s'".formatted(driverId));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2),
                        rs.getInt(3) + ""
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found fastest laptime for driverId:'%s'".formatted(driverId));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
