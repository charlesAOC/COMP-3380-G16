package ui.util;

import java.util.Arrays;

import ui.UserInterface;

/**
 * Printer
 * utility method to print query outputs
 */
public class Printer {

    /**
     * prints the header row for a query output
     * 
     * @param colData column data for the output table
     * @return table width for the output table
     */
    public static int PrintHeader(TabData[] colData) {

        // build format
        String format = BuidFormat(colData);

        // extract table headers
        Object[] colHeaders = Arrays.stream(colData).map(col -> col.getHeader()).toArray();

        // prepare header row
        String headerRow = String.format(format, colHeaders);

        // print "-" above the table
        System.out.println("-".repeat(headerRow.length()));

        // print output row
        System.out.println(headerRow);

        // print "-" below the header row
        System.out.println("-".repeat(headerRow.length()));

        // return row length
        return headerRow.length();
    }

    /**
     * Pirnt a query output row in a tabular format
     * 
     * @param colData   column data for the row that is to be printed [header,
     *                  length]
     * @param colValues values that are to be printed
     */
    public static void PrintRow(TabData[] colData, String[] colValues) {

        // format for output
        String format = BuidFormat(colData);

        // print out table row
        System.out.println(String.format(format, (Object[]) colValues));
    }

    /**
     * Prints a footer for the output table
     * 
     * @param tableWidth width of the output table (col width it passed from
     *                   PrintHeader)
     */
    public static void PrintFooter(int tableWidth) {
        System.out.println("-".repeat(tableWidth));
    }

    /**
     * header for the driver bio display
     */
    public static void PrintBioHeader() {
        // set header
        String header = UserInterface.getUIMode().getDisplay().toUpperCase() + "BIO";

        // display header
        PirntBioFooter();
        System.out.println(String.format("| %-57s|", header));
        PirntBioFooter();
    }

    /**
     * print a row for the driver bio
     * 
     * @param key   header for the row
     * @param value value for the row
     */
    public static void PrintBioRow(String key, String value) {
        System.out.println(String.format("| %-25s| %-30s|", key, value));
    }

    /**
     * footer for the driver bio display
     */
    public static void PirntBioFooter() {
        System.out.println("-".repeat(60));
    }

    /**
     * helper method that build the output format
     * 
     * @param colData column data to build for
     * @return output format (string)
     */
    private static String BuidFormat(TabData[] colData) {
        // format for output
        String format = "";

        // build up format based on col widths
        for (TabData t : colData) {
            format += "|%" + t.getMaxLenght() + "s";
        }
        format += "|"; // close the table

        return format;
    }
}
