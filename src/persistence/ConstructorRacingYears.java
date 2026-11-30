package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;

/**
 * ConstructorRacingYears
 * get the active racing years of a constructor
 */
public class ConstructorRacingYears extends Query {

    /**
     * year constructor started and ended racing
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        String iD = args[0].trim();

        String str = """
                SELECT min(ra.[year]) AS x,
                       max(ra.[year]) AS y,
                       (max(ra.[year]) - 2024) AS z
                FROM   %s AS c
                       INNER JOIN
                       %s AS re
                       ON c.constructorId = re.constructorId
                       INNER JOIN
                       %s AS ra
                       ON re.raceId = ra.raceId
                WHERE  c.constructorId = ?;
                """.formatted(Table.CONSTRUCTOR, Table.RESULT, Table.RACE);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setInt(1, Integer.parseInt(iD));

            ResultSet rs = stmt.executeQuery();

            stmt.setInt(1, Integer.parseInt(iD));

            // get the result | set constructor bio info
            while (rs.next()) {
                Printer.PrintBioRow("Start Year", rs.getString(1));
                Printer.PrintBioRow("End Year", rs.getString(2));
                Printer.PrintBioRow("Is Active", (rs.getInt(3) == 0) + "");

            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
}
