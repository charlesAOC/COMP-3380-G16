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
 * SprintWeekendPointsHaul
 * Combines constructor points earned in Sprint races with main Grand Prix
 * constructor results to calculate total weekend point hauls during
 * Sprint-format events.
 */
public class SprintWeekendPointsHaul extends Query {

    /**
     * Display all Sprint weekend constructor point hauls ordered by total points
     * descending.
     *
     * @see persistence.Query#executeQuery()
     */
    @Override
    public void executeQuery() {
        runQuery(null);
    }

    /**
     * Display Sprint weekend constructor point hauls, optionally filtered by
     * constructor name/ref, Grand Prix name, or year.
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
                        SELECT ra.year,
                               ra.name AS grand_prix,
                               c.name AS constructor_name,
                               SUM(sr.points) AS sprint_points,
                               cr.points AS main_race_points,
                               (SUM(sr.points) + cr.points) AS total_weekend_points
                        FROM %s sr
                        JOIN %s cr ON sr.raceId = cr.raceId AND sr.constructorId = cr.constructorId
                        JOIN %s c ON sr.constructorId = c.constructorId
                        JOIN %s ra ON sr.raceId = ra.raceId
                        WHERE c.name LIKE ?
                           OR c.constructorRef LIKE ?
                           OR ra.name LIKE ?
                           OR CAST(ra.year AS VARCHAR(10)) LIKE ?
                        GROUP BY ra.raceId, ra.year, ra.name, c.constructorId, c.name, cr.points
                        ORDER BY total_weekend_points DESC;
                        """.formatted(Table.SPRINT_RESULT, Table.CONSTRUCTOR_RESULT, Table.CONSTRUCTOR, Table.RACE)
                : """
                        SELECT ra.year,
                               ra.name AS grand_prix,
                               c.name AS constructor_name,
                               SUM(sr.points) AS sprint_points,
                               cr.points AS main_race_points,
                               (SUM(sr.points) + cr.points) AS total_weekend_points
                        FROM %s sr
                        JOIN %s cr ON sr.raceId = cr.raceId AND sr.constructorId = cr.constructorId
                        JOIN %s c ON sr.constructorId = c.constructorId
                        JOIN %s ra ON sr.raceId = ra.raceId
                        GROUP BY ra.raceId, ra.year, ra.name, c.constructorId, c.name, cr.points
                        ORDER BY total_weekend_points DESC;
                        """.formatted(Table.SPRINT_RESULT, Table.CONSTRUCTOR_RESULT, Table.CONSTRUCTOR, Table.RACE);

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
                    ? "Searching Sprint weekend total points hauls matching '%s'".formatted(filter)
                    : "Searching Sprint weekend total points hauls");

            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("year", 8),
                    new TabData("grand_prix", 30),
                    new TabData("constructor", 25),
                    new TabData("sprint_pts", 12),
                    new TabData("main_pts", 12),
                    new TabData("total_pts", 12)
            };

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            // initialize pagination
            Pagination pagination = new Pagination(null);

            // print output rows
            while (rs.next() && !pagination.isTerminated()) {
                String[] colValues = {
                        rs.getInt("year") + "",
                        rs.getString("grand_prix"),
                        rs.getString("constructor_name"),
                        "%.1f".formatted(rs.getDouble("sprint_points")),
                        "%.1f".formatted(rs.getDouble("main_race_points")),
                        "%.1f".formatted(rs.getDouble("total_weekend_points"))
                };

                Printer.PrintRow(tableData, colValues);

                // trigger pagination at page limit
                pagination.paginate(tableData, tableWidth);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found Sprint weekend total points hauls");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
