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

/**
 * SelectConstructorByID
 * select constructorId, constructorRef, name and nationality of a constructor
 * with a passed constructorId
 */
public class SelectConstructorByID extends Query {

    /**
     * select constructorId, constructorRef, name and nationality of a constructor
     * with a passed constructorId
     * 
     * @see persistence.Query#executeQuery(java.lang.String[])
     */
    @Override
    public void executeQuery(String... args) {

        // extract the search term
        String constructorId = args[0].trim();

        // handle invalid inputs
        if (!Strings.IsValidCell(constructorId)) {
            Prompter.PromptInvalidArgs();
            return;
        }

        String str = """
                SELECT *
                FROM   %s
                WHERE  constructorId = ?;
                """.formatted(table(TableName.CONSTRUCTOR));

        // init connection
        Connection connection = DBConnection.GetConnection();
        try (PreparedStatement statement = connection.prepareStatement(str)) {

            statement.setInt(1, Integer.parseInt(constructorId));

            ResultSet res = statement.executeQuery();

            // get the result | set driver bio info
            while (res.next()) {
                Printer.PrintBioRow("ConstructorId", res.getInt(1) + "");
                Printer.PrintBioRow("ConstructorRef", res.getString(2));
                Printer.PrintBioRow("Name", res.getString(3));
                Printer.PrintBioRow("Nationality", res.getString(4));
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

}
