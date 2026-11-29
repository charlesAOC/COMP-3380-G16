package logic;

import java.util.Map;

import logic.util.Strings;
import persistence.FastestPitStops;
import persistence.DriverConstructors;
import persistence.DriverCurrentConstructor;
import persistence.DriverFastestLapTime;
import persistence.DriverFastestSpeed;
import persistence.DriverFinishPos;
import persistence.DriverPodium;
import persistence.SearchDriver;
import persistence.SelectDriverByID;
import ui.Printer;
import ui.Prompter;
import ui.UIMode;
import ui.UserInterface;

/**
 * DriverQueryServices
 * class that handles commands while in driver profile mode
 */
public class DriverQueryServices extends QueryServices {

    // class prop to hold ID. makes driver querying easier
    protected static String ID = null;

    /**
     * Map to organise queries
     * Key -> console command
     * Value -> function corresponding to command
     */
    private static final Map<String, Runnable> map = Map.ofEntries(
            Map.entry("h", () -> printHelp()),
            Map.entry("search", () -> new SearchDriver().executeQuery(USERARG)),
            Map.entry("set", () -> SetID(USERARG)),
            Map.entry("bio", () -> DisplayDriverBio(IsSet() ? ID : USERARG)),
            Map.entry("fin", () -> new DriverFinishPos().executeQuery(IsSet() ? ID : USERARG)),
            Map.entry("flt", () -> new DriverFastestLapTime().executeQuery(IsSet() ? ID : USERARG)),
            Map.entry("con", () -> new DriverConstructors().executeQuery(IsSet() ? ID : USERARG)),
            Map.entry("pod", () -> new DriverPodium().executeQuery(IsSet() ? ID : USERARG)),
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
        System.out.println("search <name>         - search for drivers with <name> in their first/last name");
        System.out.println("set <driverId>        - Set/unset <driverId> in memory");
        System.out.println("bio <driverId>        - Display bio for driver with driverId <driverId>");
        System.out.println("fin <driverId>        - Display finish position counts for <driverId>");
        System.out.println("flt <driverId>        - Display fastest lap times for <driverId> on each circuit");
        System.out.println("con <driverId>        - Display all constructors <driverId> has raced for");
        System.out.println("pod <driverId>        - Display all podium appearances for <driverId>");
        System.out.println();
    }

    /**
     * Display a bio for the Driver with the passed driverId
     * 
     * @param arg driverId to display
     */
    private static void DisplayDriverBio(String driverId) {

        if (!Strings.IsValidCell(driverId)) {
            Prompter.PromptInvalidArgs();
            return;
        }

        // print header for bio
        Printer.PrintBioHeader();

        // get driver bio info and set driver class
        new SelectDriverByID().executeQuery(driverId);

        // fastest speed
        new DriverFastestSpeed().executeQuery(driverId);

        // get fastest lap info and set driver class
        new FastestPitStops().executeQuery(driverId);

        // current constructor
        new DriverCurrentConstructor().executeQuery(driverId);

        // print footer
        Printer.PirntBioFooter();
    }

    /**
     * save a driverId in memory for quicker querying
     * 
     * @param id id to store in memory
     */
    protected static void SetID(String id) {

        String errorMsg = "Invalid ID. Please enter a number OR search IDs with search <name>";

        // make sure id isnt null or blank
        if (!Strings.IsValidCell(id)) {
            System.out.println(errorMsg);
            return;
        }

        try {
            // test that it is a valid number
            Integer.parseInt(id);

            Prompter.PromptInvalidArgs();

            SetID(id, UserInterface.getUIMode().getPrompt());
        } catch (NumberFormatException e) {

            // if non-integer is passed
            System.out.println(errorMsg);
        }

    }

    /**
     * save a driverId in memory for quicker querying
     * 
     * @param id     id to store in memory
     * @param uiMode current UIMOde
     */
    protected static void SetID(String id, String uiMode) {

        // prompt user
        if (Strings.IsValidCell(id)) {
            System.out.println(uiMode + ": <" + id + "> has been saved in memory.");
            System.out.println(uiMode + " no longer needs to be passed with each command.");
            System.out.println("Enter 'set' with NO %s to unset.".formatted(uiMode));
        } else {
            System.out.println(uiMode + ": <" + ID + "> has been removed from memory.");
        }

        // set prop
        ID = id;
    }

    /**
     * check if the ID was set
     * 
     * @return true if ID is not null
     */
    protected static boolean IsSet() {
        return ID != null;
    }

    /**
     * leave driver profile mode.
     * back to default mode
     */
    protected static void LeaveMode() {
        System.out.println("Leaving %s mode...".formatted(UserInterface.getUIMode().getDisplay()));
        System.out.println("Type h for help.");
        UserInterface.SetUIMode(UIMode.DEFAULT);
    }
}
