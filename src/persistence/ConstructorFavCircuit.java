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
 * ConstructorFavCircuit
 * favourite track for each constructor (best avg position)
 */
public class ConstructorFavCircuit extends Query {

    /**
     * constructors favourite circuit
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String iD = args[0].trim();

        String str = """
                SELECT   ci.circuitId,
                         ci.name,
                         avg(re.[position]) AS avg,
                         count(*) AS app
                FROM     %s AS c
                         INNER JOIN
                         %s AS re
                         ON c.constructorId = re.constructorId
                         INNER JOIN
                         %s AS ra
                         ON re.raceId = ra.raceId
                         INNER JOIN
                         %s AS ci
                         ON ra.circuitId = ci.circuitId
                WHERE    c.constructorId = ?
                GROUP BY ci.circuitId, ci.name
                ORDER BY avg, app DESC;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT, Table.RACE, Table.CIRCUIT);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(iD));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("circuitId", 10),
                    new TabData("Circuit Name", 40),
                    new TabData("Avg finish Pos", 15),
                    new TabData("Number of Apps", 15),
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for favourite circuit for constructorId: %s"
                            .formatted(iD));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2),
                        rs.getInt(3) + "",
                        rs.getInt(4) + ""
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found all favourite circuit for constructorId:'%s'"
                    .formatted(iD));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
