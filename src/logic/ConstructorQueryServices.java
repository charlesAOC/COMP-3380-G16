package logic;

import java.util.Map;

import persistence.ConstructorActiveDrivers;
import persistence.ConstructorAvgPolDif;
import persistence.ConstructorAvgPos;
import persistence.ConstructorDrivers;
import persistence.ConstructorFavCircuit;
import persistence.ConstructorRacingYears;
import persistence.SearchConstructor;
import persistence.SelectConstructorByID;
import ui.util.Printer;

/**
 * ConstructorQueryServices
 * class handles queries pertaining to constructors
 */
public class ConstructorQueryServices extends DriverQueryServices {

    // commands requiring integer/string arguments
    private static String[] REQ_INT = { "bio", "drivers", "svf", "fav" };
    private static String[] REQ_STR = { "search" };

    /**
     * Map to organise queries
     * Key -> console command
     * Value -> function corresponding to command
     */
    private static final Map<String, Runnable> MAP = Map.ofEntries(
            Map.entry("h", () -> printHelp()),
            Map.entry("set", () -> SetID(USERARG)),
            Map.entry("search", () -> new SearchConstructor().executeQuery(USERARG)),
            Map.entry("drivers", () -> new ConstructorDrivers().executeQuery(IsSet() ? ID : USERARG)),
            Map.entry("svf", () -> new ConstructorAvgPolDif().executeQuery(IsSet() ? ID : USERARG)),
            Map.entry("fav", () -> new ConstructorFavCircuit().executeQuery(IsSet() ? ID : USERARG)),
            Map.entry("bio", () -> DisplayConstructorBio(IsSet() ? ID : USERARG)),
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

        return Execute(cmd, arg, MAP, REQ_INT, REQ_STR);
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
        System.out.println("bio <constructorId>           - Display bio for <constructorId>");
        System.out.println("fav <constructorId>           - Display favourite circuit data for <constructorId>");
        System.out.println(
                "svf <constructorId>           - Display avg finish pos. for each starting pos. for <constructorId>");
        System.out.println("drivers <constructorId>       - Display all drivers that have raced for <constructorId>");
        System.out.println("\n-------------------APP CONFIGURATIONS-------------------");
        System.out.println("-p <integer>       - Set pagination limit");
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

        // get the year a constructor started and ended racing
        new ConstructorRacingYears().executeQuery(id);

        // get active drivers
        new ConstructorActiveDrivers().executeQuery(id);

        // average finish position
        new ConstructorAvgPos().executeQuery(id);

        // print footer
        Printer.PirntBioFooter();
    }

}
