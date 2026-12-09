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
     * find all the constructors a driver has results for
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        String str = """
              SELECT c.name AS constructor_name, COUNT(cs.constructorStandingsId) AS championship_titles, SUM(cs.wins) AS title_season_wins
                FROM constructor_standing cs
                JOIN race ra ON cs.raceId = ra.raceId
                JOIN constructor c ON cs.constructorId = c.constructorId
                WHERE cs.position = 1 
                AND ra.round = (
                SELECT MAX(round) 
                FROM race 
                WHERE year = ra.year
                )
                GROUP BY c.constructorId, c.name
                ORDER BY championship_titles DESC, title_season_wins DESC;

                """;

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("constructor", 40),
                    new TabData("championships", 20)
            };

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // print output rows
            while (rs.next()) {
                String constructorName = rs.getString("constructor_name");
                String championships = rs.getString("championships");

                Printer.PrintRow(tableData, new String[] { constructorName, championships });
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        
    }
    
}
