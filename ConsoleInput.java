package ui;

import java.util.Scanner;

public class ConsoleInput {
    // Scanner reads keyboard input from the console.
    private final Scanner scanner = new Scanner(System.in);

    // Read one line of text.
    public String readLine() {
        return scanner.nextLine();
    }

    // Read a password as normal text. The characters will be visible.
    public String readPassword() {
        return scanner.nextLine();
    }

    // Read a number. If the input is not a number, ask again.
    public int readInt() {
        while (true) {
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException error) {
                System.out.print("Invalid input! Please enter a number: ");
            }
        }
    }
}