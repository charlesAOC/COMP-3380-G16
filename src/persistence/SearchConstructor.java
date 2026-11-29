package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import logic.DBConnection;
import logic.TableName;
import logic.util.Strings;
import ui.Printer;
import ui.Prompter;
import ui.util.TabData;

public class SearchConstructor extends Query {

    @Override
    public void executeQuery(String... args) {
        // extract the search term
        String searchTerm = args[0].trim();

        // if no search term is passed, display the drivers column
        if (!Strings.IsValidCell(searchTerm)) {
            System.out.println("Invalid search parameter. Please enter a valid string.");
            return;
        }

        String str = """
                SELECT   constructorId,
                         constructorRef,
                         name
                FROM     %s
                WHERE    name LIKE ?
                         OR constructorRef LIKE ?
                ORDER BY name;
                """.formatted(table(TableName.CONSTRUCTOR));

        Connection connection = DBConnection.GetConnection();

        try (PreparedStatement stmt = connection.prepareStatement(str)) {

            // set prepared statement params
            stmt.setString(1, "%" + searchTerm + "%");
            stmt.setString(2, "%" + searchTerm + "%");

            // execute statement
            ResultSet rs = stmt.executeQuery();

            // table config
            TabData[] tableData = {
                    new TabData("constructorId", 15),
                    new TabData("constructorRef", 30),
                    new TabData("name", 45)
            };

            // prompt the user
            Prompter prompt = new Prompter(
                    "Searching for constructors with '%s' in their name/ref".formatted(searchTerm));

            // print output header
            int tableWidth = Printer.PrintHeader(tableData);

            while (rs.next()) {

                String[] colValues = {
                        rs.getInt(1) + "",
                        rs.getString(2),
                        rs.getString(3)
                };

                // print output row
                Printer.PrintRow(tableData, colValues);
            }

            // print output footer
            Printer.PrintFooter(tableWidth);

            // prompt the user
            prompt.endPrompt("Found constructors with '%s' in their name/ref".formatted(searchTerm));

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
