package persistence;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import ui.util.Printer;
import ui.util.TabData;

public class CareerGPWins extends Query {

    @Override
    public void executeQuery() {

        String str = """
               SELECT d.forename, d.surname, COUNT(r.resultId) AS total_wins
FROM driver d
JOIN result r ON d.driverId = r.driverId
WHERE r.position = 1
GROUP BY d.driverId, d.forename, d.surname
ORDER BY total_wins DESC;
""";

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {

            ResultSet rs = stmt.executeQuery();

            // get the result | set driver bio info
            while (rs.next()) {
                Printer.PrintBioRow("Career GP Wins", rs.getInt(1) + "");
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }
    
}
