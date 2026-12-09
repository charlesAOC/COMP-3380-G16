package persistence;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;    
import ui.util.TabData;
public class ConstructorChampionships extends Query {

    /**
     * Find constructor championship titles for constructors matching the search term
     * 
     * args - constructor name/ref search term
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        String searchTerm = args[0].trim();

        String str = """
                SELECT c.name AS constructor_name,
                       COUNT(cs.constructorStandingsId) AS championship_titles,
                       SUM(cs.wins) AS title_season_wins
                FROM %s cs
                JOIN %s ra ON cs.raceId = ra.raceId
                JOIN %s c ON cs.constructorId = c.constructorId
                WHERE cs.position = 1
                  AND ra.round = (
                      SELECT MAX(round)
                      FROM %s
                      WHERE year = ra.year
                  )
                  AND (c.name LIKE ? OR c.constructorRef LIKE ?)
                GROUP BY c.constructorId, c.name
                ORDER BY championship_titles DESC, title_season_wins DESC;
                """.formatted(Table.CONSTRUCTOR_STANDING, Table.RACE, Table.CONSTRUCTOR, Table.RACE);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            stmt.setString(1, "%" + searchTerm + "%");
            stmt.setString(2, "%" + searchTerm + "%");

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("constructor", 40),
                    new TabData("championships", 20),
                    new TabData("title season wins", 20)
            };

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // print output rows
            while (rs.next()) {
                String constructorName = rs.getString("constructor_name");
                String championships = rs.getString("championship_titles");
                String titleSeasonWins = rs.getString("title_season_wins");

                Printer.PrintRow(tableData, new String[] { constructorName, championships, titleSeasonWins });
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

}
