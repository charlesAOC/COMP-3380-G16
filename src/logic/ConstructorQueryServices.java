package logic;

import java.util.Map;

import ui.Prompter;
import ui.UIMode;
import ui.UserInterface;

/**
 * ConstructorQueryServices
 * class handles queries pertaining to constructors
 */
public class ConstructorQueryServices extends DriverQueryServices {

    /**
     * Map to organise queries
     * Key -> console command
     * Value -> function corresponding to command
     */
    private static final Map<String, Runnable> map = Map.ofEntries(
            Map.entry("h", () -> printHelp()),
            // Map.entry("search", () -> new SearchDriver().executeQuery(USERARG)),
            // Map.entry("set", () -> SetDriverID(USERARG)),
            // Map.entry("bio", () -> DisplayDriverBio(IsSet() ? DRIVERID : USERARG)),
            Map.entry("clear", () -> Prompter.ClearConsole()),
            Map.entry("back", () -> leaveConstructorMode()));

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
        System.out.println("h                     - Display list of commands");
        System.out.println("back                  - Leave driver profile mode");
        System.out.println("clear                 - Clear console");
        System.out.println("q                     - Quit");
        // System.out.println("search <name> - search for drivers with <name> in their
        // first/last name");
        // System.out.println("set <driverId> - Set/unset <driverId> in memory");
        // System.out.println("bio <driverId> - Display bio for driver with driverId
        // <driverId>");
        System.out.println();
    }

    /**
     * leave constructor profile mode.
     * back to default mode
     */
    private static void leaveConstructorMode() {
        System.out.println("Leaving constructor mode...");
        System.out.println("Type h for help.");
        UserInterface.SetUIMode(UIMode.DEFAULT);
    }
}
