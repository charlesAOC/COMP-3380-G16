package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.TableName;
import ui.Printer;
import ui.Prompter;
import ui.util.TabData;

/**
 * DriverConstructors
 * All the constructors a driver has raced for (has race results for)
 */
public class DriverConstructors extends Query {

    @Override
    public void executeQuery() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'executeQuery'");
    }

    /**
     * find all the constructors a driver has results for
     * 
     * args - driverId
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        // TODO handle invalids
        String driverId = args[0].trim();

        String str = """
                SELECT   d.driverId,
                         c.name
                FROM     %s AS d
                         INNER JOIN
                         %s AS r
                         ON d.driverId = r.driverId
                         INNER JOIN
                         %s AS c
                         ON r.constructorId = c.constructorId
                WHERE    d.driverId = ?
                GROUP BY d.driverId, c.name, c.constructorId;""".formatted(table(TableName.DRIVER),
                table(TableName.RESULT), table(TableName.CONSTRUCTOR));

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(driverId));

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("constructor", 40)
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for all constructor associated with driverId:'%s'".formatted(driverId));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2)
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found all constructor associated with driverId:'%s'".formatted(driverId));

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
