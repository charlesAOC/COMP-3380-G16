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

public class DriverPodium extends Query {

    /**
     * Display all podium finishes for a driver, sorted by race year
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
                SELECT d.driverId,
                       ra.year,
                       c.name,
                       re.position,
                       re.grid
                FROM   %s AS d
                       INNER JOIN
                       %s AS re
                       ON d.driverId = re.driverId
                       INNER JOIN
                       %s AS ra
                       ON ra.raceId = re.raceId
                       INNER JOIN
                       %s AS c
                       ON ra.circuitId = c.circuitId
                WHERE  d.driverId = ?
                       AND re.position IN (1, 2, 3)
                ORDER BY ra.year DESC;
                                """.formatted(table(TableName.DRIVER),
                table(TableName.RESULT), table(TableName.RACE), table(TableName.CIRCUIT));

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(driverId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("year", 12),
                    new TabData("name", 40),
                    new TabData("position", 10),
                    new TabData("grid", 10)
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for all podium appearances for driverId:'%s'".formatted(driverId));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2),
                        rs.getString(3),
                        rs.getInt(4) + "",
                        rs.getInt(5) + ""
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found all podium appearances for driverId:'%s'".formatted(driverId));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
