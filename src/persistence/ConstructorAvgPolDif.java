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
 * ConstructorAvgPolDif
 * the average finish position for each starting position
 * sorted by starting position asc
 */
public class ConstructorAvgPolDif extends Query {

    /**
     * average finish position for each starting position
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String iD = args[0].trim();

        String str = """
                SELECT   c.constructorId,
                         r.grid AS 'pol position',
                         avg(r.[position]) AS 'avg finish pos',
                         r.grid - avg(r.[position]) AS diff
                FROM     %s AS c
                         INNER JOIN
                         %s AS r
                         ON c.constructorId = r.constructorId
                WHERE    c.constructorId = ?
                         AND r.grid > 0
                GROUP BY c.constructorId, r.grid
                ORDER BY r.grid;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(iD));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("constructorId", 15),
                    new TabData("Starting Pos.", 15),
                    new TabData("Finish Pos.", 15),
                    new TabData("Difference", 15),
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for average finish position for each starting position for constructorId: %s"
                            .formatted(iD));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getInt(2) + "",
                        rs.getInt(3) + "",
                        rs.getInt(4) + ""
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found all average finish position for each starting position for constructorId:'%s'"
                    .formatted(iD));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
