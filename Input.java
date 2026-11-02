package com.airline.ui;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Reads validated values from the console, asking again after invalid input. */
public class Input {
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm");

    private final Scanner scanner;

    public Input(Scanner scanner) {
        this.scanner = scanner;
    }

    public String text(String label) {
        while (true) {
            String value = optionalText(label);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field is required.");
        }
    }

    public String optionalText(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    public int number(String label) {
        while (true) {
            try {
                return Integer.parseInt(text(label));
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    public int positiveNumber(String label) {
        while (true) {
            int value = number(label);
            if (value > 0) {
                return value;
            }
            System.out.println("Enter a number above 0.");
        }
    }

    public BigDecimal money(String label) {
        while (true) {
            try {
                BigDecimal value = new BigDecimal(text(label));
                if (value.signum() >= 0) {
                    return value;
                }
                System.out.println("Enter 0 or more.");
            } catch (NumberFormatException e) {
                System.out.println("Enter an amount such as 4999.50.");
            }
        }
    }

    public LocalDateTime dateTime(String label) {
        while (true) {
            try {
                return LocalDateTime.parse(text(label + " (yyyy-MM-dd HH:mm)"), DATE_TIME);
            } catch (DateTimeParseException e) {
                System.out.println("Use a format such as 2026-12-25 09:30.");
            }
        }
    }
}
