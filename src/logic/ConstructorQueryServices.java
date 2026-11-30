package logic;

import java.util.Arrays;
import java.util.Map;

import logic.util.Strings;
import persistence.SearchConstructor;
import persistence.SelectConstructorByID;
import ui.Printer;
import ui.Prompter;

/**
 * ConstructorQueryServices
 * class handles queries pertaining to constructors
 */
public class ConstructorQueryServices extends DriverQueryServices {

    // fields requiring integer args
    private static String[] REQIURED = { "bio" };

    /**
     * Map to organise queries
     * Key -> console command
     * Value -> function corresponding to command
     */
    private static final Map<String, Runnable> map = Map.ofEntries(
            Map.entry("h", () -> printHelp()),
            Map.entry("set", () -> SetID(USERARG)),
            Map.entry("search", () -> new SearchConstructor().executeQuery(USERARG)),
            Map.entry("bio", () -> DisplayConstructorBio(IsSet() ? ID : USERARG)),
            Map.entry("clear", () -> Prompter.ClearConsole()),
            Map.entry("back", () -> LeaveMode()));

    /**
     * method eecute UI commands.
     * The main method that is called by the UI to perform user commands
     * 
     * @param cmd command to run
     * @param arg argument passed with command
     * @return true if command was recognised and executed | false otherwise
     */
    public static boolean Execute(String cmd, String arg) {

        boolean commandFound = false;

        // check if command exists
        if (map.get(cmd) != null) {

            // check if its a command requiring integer ID
            boolean mustBeNumeric = Arrays.stream(REQIURED).anyMatch(val -> val.equals(cmd));

            try {

                // if ID ist stored and has to be numeric. perform validation check
                if (mustBeNumeric && !IsSet()) {
                    Integer.parseInt(arg);

                    // additional check for valid arg
                    if (!Strings.IsValidCell(arg)) {
                        Prompter.PromptInvalidArgs();
                        return commandFound;
                    }
                }

                // set static field
                USERARG = arg;

                // run command
                map.get(cmd).run();

            } catch (NumberFormatException e) {

                // terminate here if args are invalid and cmd is not search
                Prompter.PromptInvalidArgs();
            } finally {

                // set command found
                commandFound = true;
            }
        }
        return commandFound;
    }

    // print the help prompt
    private static void printHelp() {
        System.out.println("Available commands:");
        System.out.println("h                             - Display list of commands");
        System.out.println("back                          - Leave constructor profile mode");
        System.out.println("clear                         - Clear console");
        System.out.println("q                             - Quit");
        System.out
                .println("search <name>                 - search for drivers with <name> in their name/constructorRef");
        System.out.println("set <constructorId>           - Set/unset <constructorId> in memory");
        System.out.println("bio <driverId>                - Display bio for driver with driverId <driverId>");
        System.out.println();
    }

    /**
     * Dispay the bio for a constructor
     * constructorId, constructorRed, name, nationality
     * 
     * @param id for constructor to display bio
     */
    private static void DisplayConstructorBio(String id) {

        // print header for bio
        Printer.PrintBioHeader();

        // display constructor id
        new SelectConstructorByID().executeQuery(id);

        // print footer
        Printer.PirntBioFooter();
    }

}
