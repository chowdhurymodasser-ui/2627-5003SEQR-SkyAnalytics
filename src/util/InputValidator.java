
package util;

import java.util.Scanner;

public class InputValidator {

    public static int readInteger(
            Scanner scanner, String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a whole number.");
            }
        }
    }

    public static int readRange(
            Scanner scanner,
            String message,
            int minimum,
            int maximum) {

        while (true) {

            int value = readInteger(scanner, message);

            if (value >= minimum && value <= maximum) {
                return value;
            }

            System.out.println(
                    "Enter a number between "
                    + minimum + " and " + maximum + ".");
        }
    }

    public static String readText(
            Scanner scanner, String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    public static boolean readYesNo(
            Scanner scanner, String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("Y")
                    || input.equalsIgnoreCase("YES")) {

                return true;
            }

            if (input.equalsIgnoreCase("N")
                    || input.equalsIgnoreCase("NO")) {

                return false;
            }

            System.out.println("Please enter Y or N.");
        }
    }
}
