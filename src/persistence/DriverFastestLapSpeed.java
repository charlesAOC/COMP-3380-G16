package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import logic.util.Strings;
import ui.util.Printer;
import ui.util.Prompter;
import ui.util.TabData;

/**
 * DriverFastestLapSpeed
 * fastest lap speed for a driver on every circuit conpared to the fastest ever
 * recorded on that circuit
 */
public class DriverFastestLapSpeed extends Query {

    /**
     * fastest lap speed for a driver on every circuit conpared to the fastest ever
     * recorded on that circuit
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        String driverId = args[0].trim();

        String str = """
                SELECT   dri.driverId AS driverId,
                         tot.driverId AS fastestId,
                         tot.name AS track,
                         dri.driver_fastest_speed AS driver_speed,
                         dri.driver_year AS driver_year,
                         tot.ov_fastest_speed AS fastest_speed,
                         CONCAT(tot.forename, ' ', tot.surname) AS fastest_fullname,
                         tot.ov_year AS fastest_year
                FROM     (SELECT c.circuitId,
                                 c.name,
                                 d.driverId,
                                 d.forename,
                                 d.surname,
                                 ra.[year] AS ov_year,
                                 re.fastestLapSpeed AS ov_fastest_speed
                          FROM   %s AS d
                                 INNER JOIN
                                 %2$s AS re
                                 ON d.driverId = re.driverId
                                 INNER JOIN
                                 %3$s AS ra
                                 ON ra.raceId = re.raceId
                                 INNER JOIN
                                 %4$s AS c
                                 ON ra.circuitId = c.circuitId
                          WHERE  re.resultId = (SELECT   TOP (1) rr.resultId
                                                FROM     %2$s AS rr
                                                         INNER JOIN
                                                         %3$s AS ff
                                                         ON rr.raceId = ff.raceId
                                                         INNER JOIN
                                                         %4$s AS cc
                                                         ON ff.circuitId = cc.circuitId
                                                WHERE    cc.circuitId = c.circuitId
                                                ORDER BY rr.fastestLapSpeed DESC, ff.[year])) AS tot
                         LEFT OUTER JOIN
                         (SELECT c.circuitId,
                                 c.name,
                                 re.driverId,
                                 ra.[year] AS driver_year,
                                 re.fastestLapSpeed AS driver_fastest_speed
                          FROM   %2$s AS re
                                 INNER JOIN
                                 %3$s AS ra
                                 ON ra.raceId = re.raceId
                                    AND re.driverId = ?
                                 INNER JOIN
                                 %4$s AS c
                                 ON ra.circuitId = c.circuitId
                          WHERE  re.resultId = (SELECT   TOP (1) rr.resultId
                                                FROM     %2$s AS rr
                                                         INNER JOIN
                                                         %3$s AS ff
                                                         ON rr.raceId = ff.raceId
                                                            AND rr.driverId = ?
                                                         INNER JOIN
                                                         %4$s AS cc
                                                         ON ff.circuitId = cc.circuitId
                                                WHERE    cc.circuitId = c.circuitId
                                                ORDER BY rr.fastestLapSpeed DESC, ff.[year])) AS dri
                         ON dri.circuitId = tot.circuitId
                ORDER BY tot.name;""".formatted(Table.DRIVER, Table.RESULT, Table.RACE, Table.CIRCUIT);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(driverId));
            stmt.setInt(2, Integer.parseInt(driverId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("circuit", 40),
                    new TabData("max driver speed", 20),
                    new TabData("year", 12),
                    new TabData("max recorder speed", 20),
                    new TabData("full name", 40),
                    new TabData("year", 12),
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching fastest lasptime for driverId:'%s'".formatted(driverId));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                // if the driver holds the record asterics it
                String holdsRecord = rs.getInt(1) == rs.getInt(2) ? "*" : "";

                // for driver speed col formatting. null values are ugly
                String driverSpeed = String.format("%.4f", rs.getFloat(4));

                String[] colValues = {
                        rs.getString(3),
                        String.format("%s %s", holdsRecord, rs.getFloat(4) != 0.0 ? driverSpeed : ""),
                        Strings.IsValidCell(rs.getString(5)) ? rs.getString(5) : "",
                        rs.getFloat(6) + "",
                        rs.getString(7),
                        rs.getString(8),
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
