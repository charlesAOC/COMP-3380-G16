package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.Table;
import logic.util.Strings;
import ui.util.Pagination;
import ui.util.Printer;
import ui.util.Prompter;
import ui.util.TabData;

/**
 * GPWinsLeaderboard
 * All-time Grand Prix wins leaderboard ranked by total race victories.
 */
public class GPWinsLeaderboard extends Query {

    /**
     * Display the all-time Grand Prix wins leaderboard ordered by wins descending.
     *
     * @see persistence.Query#executeQuery()
     */
    @Override
    public void executeQuery() {
        runQuery(null);
    }

    /**
     * Display the Grand Prix wins leaderboard, optionally filtered by driver name,
     * driverRef, or nationality.
     *
     * args - optional filter string
     *
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {
        String filter = (args != null && args.length > 0 && Strings.IsValidCell(args[0]))
                ? args[0].trim()
                : null;
        runQuery(filter);
    }

    private void runQuery(String filter) {
        boolean hasFilter = filter != null;

        String str = hasFilter
                ? """
                        SELECT d.driverId,
                               d.forename,
                               d.surname,
                               d.nationality,
                               COUNT(r.resultId) AS gp_wins
                        FROM %s d
                        JOIN %s r ON d.driverId = r.driverId
                        WHERE r.position = 1
                          AND (d.forename LIKE ?
                               OR d.surname LIKE ?
                               OR d.driverRef LIKE ?
                               OR d.nationality LIKE ?)
                        GROUP BY d.driverId, d.forename, d.surname, d.nationality
                        ORDER BY gp_wins DESC, d.surname ASC;
                        """.formatted(Table.DRIVER, Table.RESULT)
                : """
                        SELECT d.driverId,
                               d.forename,
                               d.surname,
                               d.nationality,
                               COUNT(r.resultId) AS gp_wins
                        FROM %s d
                        JOIN %s r ON d.driverId = r.driverId
                        WHERE r.position = 1
                        GROUP BY d.driverId, d.forename, d.surname, d.nationality
                        ORDER BY gp_wins DESC, d.surname ASC;
                        """.formatted(Table.DRIVER, Table.RESULT);

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {
            if (hasFilter) {
                String pattern = "%" + filter + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
                stmt.setString(4, pattern);
            }

            // prompt the user
            Prompter prompt = new Prompter(hasFilter
                    ? "Searching GP wins leaderboard matching '%s'".formatted(filter)
                    : "Searching GP wins leaderboard");

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("driverId", 10),
                    new TabData("forename", 20),
                    new TabData("surname", 25),
                    new TabData("nationality", 20),
                    new TabData("gp_wins", 10)
            };

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // initialize pagination
            Pagination pagination = new Pagination(null);

            // print output rows
            while (rs.next() && !pagination.isTerminated()) {
                String[] colValues = {
                        rs.getInt("driverId") + "",
                        rs.getString("forename"),
                        rs.getString("surname"),
                        rs.getString("nationality"),
                        rs.getInt("gp_wins") + ""
                };

                Printer.PrintRow(tableData, colValues);

                // trigger pagination at page limit
                pagination.paginate(tableData, tableWidth);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found GP wins leaderboard");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
