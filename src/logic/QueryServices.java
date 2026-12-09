package logic;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;

import logic.util.Strings;
import persistence.AvgLapByCircuit;
import persistence.ConstructorChampionships;
import persistence.ConstructorPitEfficiency;
import persistence.DangerAndAttribution;
import persistence.DriverFastestSpeed;
import persistence.FastestPitStops;
import persistence.GPWinsLeaderboard;
import persistence.SearchDriver;
import persistence.SprintWeekendPointsHaul;
import ui.UserInterface;
import ui.util.Pagination;
import ui.util.Prompter;
import ui.util.UIMode;

/**
 * QueryServices.
 * Main Utility class that helps with executing defined queries
 */
public class QueryServices {

    // static store for user passed arguments
    protected static String USERARG;
    protected static String ID = null;

    // commands requiring integer/string arguments
    private static String[] REQ_INT = {}; // "-p"
    private static String[] REQ_STR = { "select", "3", "5", "6" };

    /**
     * Map to organise queries
     * Key -> console command
     * Value -> function corresponding to command
     */
    private static final Map<String, Runnable> map = Map.ofEntries(
            Map.entry("h", () -> printHelp()),
            Map.entry("Queries", () -> printQueries()),
            Map.entry("0", () -> new DangerAndAttribution().executeQuery()),
            Map.entry("1", () -> new AvgLapByCircuit().executeQuery()),
            Map.entry("2", () -> new FastestPitStops().executeQuery()),
            Map.entry("3", () -> new SearchDriver().executeQuery(USERARG)),
            Map.entry("4", () -> new DriverFastestSpeed().executeQuery()),
            Map.entry("5", () -> new ConstructorChampionships().executeQuery(USERARG)),
            Map.entry("6", () -> new ConstructorPitEfficiency().executeQuery(USERARG)),
            Map.entry("7", () -> new SprintWeekendPointsHaul().executeQuery(USERARG)),
            Map.entry("8", () -> new GPWinsLeaderboard().executeQuery(USERARG)),
            Map.entry("driver", () -> EnterDriverMode()),
            Map.entry("con", () -> EnterConstructorMode()),
            Map.entry("init", () -> InitAPP()),
            Map.entry("create", () -> CreateTables()),
            Map.entry("drop", () -> DropAllTables()),
            Map.entry("insert", () -> InsertData()),
            Map.entry("select", () -> SelectData(USERARG)),
            Map.entry("tables", () -> PrintTables()),
            Map.entry("clear", () -> Prompter.ClearConsole()),
            Map.entry("-p", () -> Pagination.setPageSize(USERARG)));

    /**
     * method eecute UI commands.
     * The main method that is called by the UI to perform user commands
     * 
     * @param cmd command to run
     * @param arg argument passed with command
     * @return true if command was recognised and executed | false otherwise
     */
    public static boolean Execute(String cmd, String arg) {

        // return commandFound;
        return Execute(cmd, arg, map, REQ_INT, REQ_STR);
    }

    /**
     * helper method execute UI commands.
     * The main method that is called by the UI to perform user commands
     * 
     * @param cmd command to run
     * @param arg argument passed with command
     * @return true if command was recognised and executed | false otherwise
     */
    protected static boolean Execute(String cmd, String arg, Map<String, Runnable> map, String[] reqINT,
            String[] reqSTR) {
        boolean commandFound = false;

        // check if command exists
        if (map.get(cmd) != null) {

            // check if its a command requiring arguments
            boolean mustBeNumeric = Arrays.stream(reqINT).anyMatch(val -> val.equals(cmd));
            boolean mustBeString = Arrays.stream(reqSTR).anyMatch(val -> val.equals(cmd));

            try {

                // if ID is not stored and has to be numeric. perform validation check
                if (mustBeNumeric && !IsSet()) {
                    Integer.parseInt(arg);
                }

                // if args are required, further validation
                if ((mustBeString || mustBeNumeric) && !IsSet() && !Strings.IsValidCell(arg)) {
                    Prompter.PromptInvalidArgs();
                    return true;// exit here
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

    /**
     * check if the ID was set
     * 
     * @return true if ID is not null
     */
    protected static boolean IsSet() {
        return ID != null;
    }

    // print the help prompt
    private static void printHelp() {
        System.out.println("Available commands:");
        System.out.println("h                  - Display help");
        System.out.println("driver             - Enter Driver profile mode");
        System.out.println("con                - Enter Constructor profile mode");
        System.out.println("init               - Create and Insert data into tables at once");
        System.out.println("create             - Create tables");
        System.out.println("drop               - Drop ALL tables");
        System.out.println("insert             - Insert data");
        System.out.println("select <table>     - Display table contents");
        System.out.println("tables             - List available tables");
        System.out.println("Queries            - List of available queries");
        System.out.println("clear              - Clear the terminal");
        System.out.println("q                  - Quit");
        System.out.println("\n-------------------APP CONFIGURATIONS-------------------");
        System.out.println("-p <integer>       - Set pagination limit");
        System.out.println();
    }

    // print the list of queries
    private static void printQueries() {
        System.out.println("Available queries:");
        System.out.println("0              - Danger and Attrition Query");
        System.out.println("1              - Average Lap Time by Circuit Query");
        System.out.println("2              - Fastest Pit Stops");
        System.out.println("3 <name>       - search driver with name matching <name>");
        System.out.println("4              - max speeds ever recorded in DESC order");
        System.out.println("5 <name>       - constructor championships matching <name>");
        System.out.println("6 <name>       - constructor pit stop efficiency matching <name>");
        System.out.println("7 [filter]     - Sprint weekend total points haul (optional constructor/race/year filter)");
        System.out.println("8 [filter]     - GP wins leaderboard (optional driver/nationality filter)");
        System.out.println();
    }

    /**
     * create and insert data into tables in one command
     */
    private static void InitAPP() {

        // create tables
        CreateTables();

        // insert data
        InsertData();
    }

    // create tables
    private static void CreateTables() {
        try {
            TableServices.CreateTables();
            System.out.println("Tables initialized.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    // insert data into tables
    private static void InsertData() {
        try {
            TableServices.InsertData();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    /**
     * Select all from a specified table
     * 
     * @param arg table name passed as argument
     */
    private static void SelectData(String arg) {

        try {
            Table table = Table.valueOf(arg.toUpperCase());
            TableServices.SelectAllFrom(table);

        } catch (IllegalArgumentException e) {
            // for invalid table names
            System.out.println("Invalid table name. Please enter 'tables' to confirm table names.");
        } catch (SQLException e) {
            // for anything wrong with the sql
            System.out.println(e.getMessage());
        }
    }

    /**
     * method to drop all tables in the db
     */
    public static void DropAllTables() {
        try {

            // prompt the user first
            Prompter.PromtUser("Confirm you wish to DROP ALL tables?\nY for YES | any other key for NO");

            Scanner scanner = ScannerHelper.GetScanner();

            if (scanner.hasNextLine()) {
                String input = scanner.nextLine();

                if (input.toLowerCase().equals("y")) {

                    // drop all tables
                    TableServices.DropTables();

                    System.out.println(
                            "\nRe-initialize DB with 'init' OR create tables with 'create' then insert data with 'insert'");
                } else {
                    System.out.println("Tables were not dropped...");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // print table names
    private static void PrintTables() {
        for (Table table : Table.values()) {
            System.out.println(table.getName());
        }
    }

    /**
     * switch to driver profile mode
     */
    private static void EnterDriverMode() {
        System.out.println("Entering Driver Profile Mode...");
        System.out.println("Type h for help.");
        UserInterface.SetUIMode(UIMode.DRIVER);
    }

    /**
     * switch to constructor profile mode
     */
    private static void EnterConstructorMode() {
        System.out.println("Entering Constructor Profile Mode...");
        System.out.println("Type h for help.");
        UserInterface.SetUIMode(UIMode.CONSTRUCTOR);
    }
}
