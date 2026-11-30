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
 * ConstructorDrivers
 * all previous drivers that have raced for a constructor, start year - end year
 * sortded by end year
 */
public class ConstructorDrivers extends Query {

    /**
     * all previous drivers for a constructor
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String iD = args[0].trim();

        String str = """
                SELECT   d.driverId,
                         d.driverRef,
                         min(ra.[year]) AS b,
                         max(ra.[year]) AS s
                FROM     %s AS c
                         INNER JOIN
                         %s AS re
                         ON c.constructorId = re.constructorId
                         INNER JOIN
                         %s AS d
                         ON re.driverId = d.driverId
                         INNER JOIN
                         %s AS ra
                         ON re.raceId = ra.raceId
                WHERE    c.constructorId = ?
                GROUP BY d.driverId, d.driverRef
                ORDER BY s DESC;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT, Table.DRIVER, Table.RACE);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(iD));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("driverRef", 20),
                    new TabData("Start Year", 12),
                    new TabData("End Year", 12),
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for all drivers that have raced for constructorId: %s".formatted(iD));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found all drivers that have raced for constructorId:'%s'".formatted(iD));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
