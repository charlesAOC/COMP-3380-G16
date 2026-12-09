package ui;

import java.util.Arrays;
import java.util.Scanner;

import logic.ConstructorQueryServices;
import logic.DriverQueryServices;
import logic.QueryServices;
import logic.ScannerHelper;
import ui.util.Prompter;
import ui.util.UIMode;

public class UserInterface {

    // UI display mode DEFAULT | Driver
    private static UIMode UI_MODE = UIMode.DEFAULT;
    private static String[] SHARED = { "clear", "-p" }; // shared commands

    // run the user interface
    public static void RunConsole() {

        // clear the console for better UX
        Prompter.ClearConsole();

        // init scanner and prompt user
        Scanner console = new Scanner(System.in);

        // pass scanner to others that may need it
        ScannerHelper.SetScanner(console);

        // welcome message
        Prompter.PromtUser("Welcome! Type h for help.");

        while (console.hasNextLine()) {

            // prepare input
            String line = console.nextLine().trim();
            String[] parts = line.split("\\s+", 2);

            String command = parts[0];
            String arg = parts.length > 1 ? parts[1] : "";

            // end process
            if (command.equals("q")) {
                break;
            }

            // check if its a shared commmand
            boolean sharedCommand = Arrays.stream(SHARED).anyMatch(val -> val.equals(command));

            // execute query with args
            boolean cmdExecuted;
            if (sharedCommand) { // if its a shared command
                cmdExecuted = QueryServices.Execute(command, arg);
            } else if (UI_MODE == UIMode.DRIVER) {
                cmdExecuted = DriverQueryServices.Execute(command, arg);
            } else if (UI_MODE == UIMode.CONSTRUCTOR) {
                cmdExecuted = ConstructorQueryServices.Execute(command, arg);
            } else {
                cmdExecuted = QueryServices.Execute(command, arg);
            }

            // set msg if no command found | otherwise null
            String msg = !cmdExecuted ? "Unknown command. Type h for help." : null;

            // next command
            Prompter.PromtUser(msg);
        }

        console.close();
        System.out.println("Exiting user interface...");
    }

    // getter
    public static UIMode getUIMode() {
        return UI_MODE;
    }

    // setter
    public static void SetUIMode(UIMode uiMode) {
        UI_MODE = uiMode;
    }
}
