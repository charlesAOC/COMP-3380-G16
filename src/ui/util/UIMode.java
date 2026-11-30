package ui.util;

/**
 * UIMode
 * enum represents the current user interface mode
 * default - dafault mode
 * driver - driver profile mode
 * constructor - constructor profile mode
 */
public enum UIMode {
    DEFAULT("db > ", ""),
    DRIVER("driver > ", "driver"),
    CONSTRUCTOR("constructor > ", "constructor");

    // UI cursor
    private final String cursor;

    // display mode
    private final String display;

    UIMode(String cursor, String display) {
        this.cursor = cursor;
        this.display = display;
    }

    public String getCursor() {
        return cursor;
    }

    /**
     * [constructor, driver]
     * 
     * @return display for UI
     */
    public String getDisplay() {
        return display;
    }

    /**
     * [constructorId, driverId]
     * 
     * @return prompt for UI
     */
    public String getPrompt() {
        return display + "Id";
    }
}
