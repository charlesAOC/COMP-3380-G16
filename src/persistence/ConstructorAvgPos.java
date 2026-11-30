package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;

/**
 * ConstructorAvgPos
 * constructors average finishing position
 */
public class ConstructorAvgPos extends Query {

    /**
     * average finishing position for a constructor
     * args - constructorId
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String iD = args[0].trim();

        String str = """
                SELECT avg(position)
                FROM   %s AS c
                       INNER JOIN
                       %s AS r
                       ON c.constructorId = r.constructorId
                WHERE  c.constructorId = ?;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(iD));

            ResultSet rs = stmt.executeQuery();

            stmt.setInt(1, Integer.parseInt(iD));

            // get the result | set constructor bio info
            while (rs.next()) {
                Printer.PrintBioRow("Avg. Finish Pos.", rs.getInt(1) + "");
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
