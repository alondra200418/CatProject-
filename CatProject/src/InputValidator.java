import java.util.Scanner;
import java.util.InputMismatchException;

// The InputValidator class handles safe and validated user input
// It provides methods to read different types of input from the console while preventing errors

public class InputValidator {
    // Scanner object to read input from the user
    private Scanner sc;

    // Constructor initializes InputValidator with a Scanner
    public InputValidator(Scanner sc) {
        this.sc = sc;
    }

    // ===== Integer only =====
    // Prompts the user for an integer and ensures valid input
    public int getInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = sc.nextInt();
                sc.nextLine(); // consume the leftover newline
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
                sc.nextLine(); // clear buffer to allow retry
            }
        }
    }

    // ===== Integer in a range (for energy level 1-5) =====
    // Prompts the user for an integer within a given range (min to max)
    // Example use: energy level between 1 and 5
    public int getIntInRange(String prompt, int min, int max) {
        int value;
        while (true) {
            value = getInt(prompt); //reuse getInt method
            if (value >= min && value <= max) {
                return value;
            } else {
                System.out.println("Invalid input. Enter a number between " + min + " and " + max + ".");
            }
        }
    }

    // ===== Decimal / double only =====
    // Prompts the user for a decimal number and ensures valid input
    public double getDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = sc.nextDouble();
                sc.nextLine(); // consume leftover newline
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a decimal number.");
                sc.nextLine(); // clear buffer for retry
            }
        }
    }

    // ===== String only (letters and spaces) - Used for Names/Origin =====
    // Prompts the user for a string containing only letters and spaces
    public String getNameOrOrigin(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.matches("[a-zA-Z\\s]+")) {
                return input;
            } else {
                System.out.println("Invalid input. Only letters and spaces are allowed.");
            }
        }
    }

    // ===== Generic String (non-empty) - Used for File Paths/Descriptions/Other non-restricted text =====
    // Prompts the user for a non-empty string, allowing any characters
    public String getGenericString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            } else {
                System.out.println("Input cannot be empty.");
            }
        }
    }

    // ===== Boolean only (true/false) =====
    // Prompts the user for a boolean value ("true" or "false")
    public boolean getBoolean(String prompt) {
        while (true) {
            System.out.print(prompt + " (true/false): ");
            String input = sc.nextLine().trim().toLowerCase();
            if (input.equals("true") || input.equals("false")) {
                return Boolean.parseBoolean(input);
            } else {
                System.out.println("Invalid input. Please enter 'true' or 'false'.");
            }
        }
    }
}