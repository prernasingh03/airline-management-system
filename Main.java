package com.airline;

import com.airline.model.User;
import com.airline.service.AuthService;
import com.airline.ui.AdminMenu;
import com.airline.ui.Input;
import com.airline.ui.Printer;
import com.airline.ui.UserMenu;
import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private final Input input = new Input(new Scanner(System.in));
    private final AuthService authService = new AuthService();

    public static void main(String[] args) {
        try {
            new Main().run();
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL: " + e.getMessage());
            System.out.println("Check that MySQL is running and that config.properties is correct.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye.");
        }
    }

    private void run() throws SQLException {
        System.out.println("=== Airline Management System ===");
        if (!authService.adminExists()) {
            createFirstAdmin();
        }

        while (true) {
            System.out.println("\n1. Log in\n2. Register\n0. Exit");
            String choice = input.text("Choose");
            try {
                switch (choice) {
                    case "1" -> logIn();
                    case "2" -> register();
                    case "0" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                Printer.databaseError(e);
            }
        }
    }

    private void createFirstAdmin() throws SQLException {
        System.out.println("First run: create the administrator account.");
        authService.register(input.text("Admin username"), input.text("Admin password"), "ADMIN");
        System.out.println("Administrator created.");
    }

    private void register() throws SQLException {
        authService.register(input.text("Username"), input.text("Password"), "USER");
        System.out.println("Account created. You can log in now.");
    }

    private void logIn() throws SQLException {
        Optional<User> user = authService.login(input.text("Username"), input.text("Password"));
        if (user.isEmpty()) {
            System.out.println("Wrong username or password.");
        } else if (user.get().isAdmin()) {
            new AdminMenu(input, user.get()).show();
        } else {
            new UserMenu(input, user.get()).show();
        }
    }
}
