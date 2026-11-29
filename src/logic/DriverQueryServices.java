package logic;

import java.util.Map;

import persistence.SearchDriver;
import ui.Prompter;
import ui.UIMode;
import ui.UserInterface;

/**
 * DriverQueryServices
 * class that handles commands while in driver profile mode
 */
public class DriverQueryServices extends QueryServices {

    /**
     * Map to organise queries
     * Key -> console command
     * Value -> function corresponding to command
     */
    private static final Map<String, Runnable> map = Map.ofEntries(
            Map.entry("h", () -> printHelp()),
            Map.entry("search", () -> new SearchDriver().executeQuery(USERARG)),
            Map.entry("clear", () -> Prompter.clearConsole()),
            Map.entry("back", () -> LeaveDriverMode()));

    /**
     * method eecute UI commands.
     * The main method that is called by the UI to perform user commands
     * 
     * @param cmd command to run
     * @param arg argument passed with command
     * @return true if command was recognised and executed | false otherwise
     */
    public static boolean Execute(String cmd, String arg) {

        // set static field
        USERARG = arg;

        boolean commandFound = false;

        // check if command exists
        if (map.get(cmd) != null) {

            commandFound = true;

            // run command
            map.get(cmd).run();
        }

        return commandFound;
    }

    // print the help prompt
    private static void printHelp() {
        System.out.println("Available commands:");
        System.out.println("h                 - Display list of commands");
        System.out.println("back              - Leave driver profile mode");
        System.out.println("clear             - Clear console");
        System.out.println("q                 - Quit");
        System.out.println("search <name>     - search for drivers with <name> in their first/last name");
        System.out.println();
    }

    /**
     * leave driver profile mode.
     * back to default mode
     */
    private static void LeaveDriverMode() {
        System.out.println("Leaving driver mode...");
        UserInterface.SetUIMode(UIMode.DEFAULT);
    }
}
