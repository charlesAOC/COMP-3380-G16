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
     * find all the constructors a driver has results for
     * 
     * args - constructorId
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        String constructorId = args[0].trim();

        String str = """
                SELECT c.name AS constructor_name, AVG(p.milliseconds) AS avg_pit_duration_ms          
                FROM constructor c
                JOIN result res ON c.constructorId = res.constructorId
                JOIN pit_stop p ON res.raceId = p.raceId AND res.driverId = p.driverId
                GROUP BY c.constructorId, c.name
                ORDER BY avg_pit_duration_ms ASC;

                """.formatted(Table.CONSTRUCTOR, Table.RESULT, Table.PIT_STOP);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(constructorId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("constructorId", 15),
                    new TabData("constructor", 40),
                    new TabData("avg pit time (ms)", 20)
            };

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // print output rows
            while (rs.next()) {
                String constructorIdStr = rs.getString("constructorId");
                String constructorName = rs.getString("name");
                String avgPitTime = rs.getString("avg_pit_time");

                Printer.PrintRow(tableData, new String[] { constructorIdStr, constructorName, avgPitTime });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}