package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;
import ui.util.TabData;


public class ConstructorPitEfficiency extends Query {

    /**
     * Find median pit stop duration (excluding > 60s outliers/red flags) for
     * constructors matching the search term
     * 
     * args - constructor name/ref search term
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        String searchTerm = args[0].trim();

        String str = """
                SELECT DISTINCT
                       constructorId,
                       constructor_name,
                       median_pit_duration_ms
                FROM (
                    SELECT c.constructorId,
                           c.name AS constructor_name,
                           PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY p.milliseconds)
                               OVER (PARTITION BY c.constructorId) AS median_pit_duration_ms
                    FROM %s c
                    JOIN %s res ON c.constructorId = res.constructorId
                    JOIN %s p ON res.raceId = p.raceId AND res.driverId = p.driverId
                    WHERE (c.name LIKE ? OR c.constructorRef LIKE ?)
                      AND p.milliseconds <= 60000
                ) AS pit_medians
                ORDER BY median_pit_duration_ms ASC;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT, Table.PIT_STOP);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setString(1, "%" + searchTerm + "%");
            stmt.setString(2, "%" + searchTerm + "%");

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("constructorId", 15),
                    new TabData("constructor", 40),
                    new TabData("median pit time (ms)", 22)
            };

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // print output rows
            while (rs.next()) {
                String constructorIdStr = rs.getString("constructorId");
                String constructorName = rs.getString("constructor_name");
                String medianPitTime = "%.2f".formatted(rs.getDouble("median_pit_duration_ms"));

                Printer.PrintRow(tableData, new String[] { constructorIdStr, constructorName, medianPitTime });
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}