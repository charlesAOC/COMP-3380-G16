package ui;

import logic.util.Strings;

/**
 * Prompter
 * Utility class to prompt the user as well as keep track of the elapsed times
 * of operations.
 * 
 * HOW TO USE-
 * Create a new instance (this is the start point)
 * Call endPrompt() to mark that as the end point.
 * both take a message that is displayed to the user
 */
public class Prompter {

    // instance variables
    private long startTime; // start time of an operaion

    /**
     * Constructor.
     * Prompt user before performing an operation
     * 
     * @param msg to print to sys out
     */
    public Prompter(String msg) {
        this.startTime = System.nanoTime();
        System.out.println(msg);
    }

    /**
     * Prompt the user when the operation is complete
     * Display elapsed time
     * 
     * @param msg to print ot sys out
     */
    public void endPrompt(String msg) {
        long elapsedTime = System.nanoTime() - this.startTime;
        System.out.println(String.format("%s took %d ms", msg, (int) (elapsedTime / 1000000)));
    }

    /**
     * Display a prompt for the user
     * 
     * @param msg message to print to console
     */
    public static void PromtUser(String msg) {
        if (Strings.IsValidCell(msg)) {
            System.out.println(msg);
        }

        // request the next command
        System.out.print(UserInterface.getUIMode().getCursor());
    }

    /**
     * Prompt for invalid argument
     */
    public static void PromptInvalidArgs() {

        // set header
        String header = UserInterface.getUIMode().getDisplay();

        System.out.println(String.format("Please pass a valid %sId, Search for %<s id with 'search'...", header));

    }

    /**
     * clears the console
     */
    public static void ClearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
        System.out.println();
        System.out.print(UserInterface.getUIMode().getCursor());
    }
}
