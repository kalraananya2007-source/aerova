package com.aerova.ui;

import com.aerova.service.PilotRequestService;
import com.aerova.service.PilotService;
import com.aerova.util.ConsoleInput;
import com.aerova.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Unified application entry point for Aerova.
 * Presents role selection (User/Pilot vs Admin) and routes to the respective login and dashboard.
 */
public class AerovaApplication {
    private static final Scanner SCANNER = ConsoleInput.SCANNER;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println("\n================================================");
            System.out.println("       AEROVA - AIRPORT GROUND OPERATIONS");
            System.out.println("================================================");
            System.out.println("Select your role to continue:");
            System.out.println("1. User (Pilot) Login");
            System.out.println("2. Admin Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String choice = SCANNER.nextLine().trim();
            switch (choice) {
                case "1" -> handlePilotLogin();
                case "2" -> new AdminDashboard().start();
                case "3" -> {
                    System.out.println("Exiting Aerova. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please enter 1, 2, or 3.");
            }
        }
    }

    private static void handlePilotLogin() {
        System.out.println("\n==============================================");
        System.out.println("             AEROVA PILOT LOGIN");
        System.out.println("==============================================");
        System.out.print("Enter Pilot Username or ID (or 0 to go back): ");
        String input = SCANNER.nextLine().trim();
        if (input.equals("0") || input.isEmpty()) {
            return;
        }

        try {
            int pilotId = resolvePilotId(input);
            if (pilotId <= 0) {
                System.out.println("No active pilot account found for: " + input);
                return;
            }
            System.out.println("Login successful. Welcome, Pilot #" + pilotId + "!");
            PilotMenu pilotMenu = new PilotMenu(
                    pilotId,
                    new PilotService(),
                    new PilotRequestService(),
                    SCANNER
            );
            pilotMenu.showMenu();
        } catch (SQLException exception) {
            System.out.println("\nDatabase error: " + exception.getMessage());
            System.out.println("Check MySQL, database/schema.sql and your credentials.");
        }
    }

    private static int resolvePilotId(String input) throws SQLException {
        String sql = "SELECT user_id FROM users "
                + "WHERE (username = ? OR CAST(user_id AS CHAR) = ?) "
                + "AND role = 'PILOT' AND is_active = TRUE LIMIT 1";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, input);
            statement.setString(2, input);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("user_id");
                }
            }
        }
        return -1;
    }
}
