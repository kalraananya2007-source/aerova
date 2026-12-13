package com.aerova.ui;

import com.aerova.dao.FlightRepository;
import com.aerova.gate.GateMenu;
import com.aerova.model.*;
import com.aerova.service.*;
import com.aerova.util.ConsoleInput;
import com.aerova.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/** Console login and administrator dashboard for Aerova. */
public class AdminDashboard {
    private final Scanner scanner = ConsoleInput.SCANNER;
    private final AdminAuthService authService = new AdminAuthService();

    public void start() {
        try {
            if (!authService.hasAdminAccount()) {
                setupFirstAdmin();
            }
            if (!login()) {
                System.out.println("Login cancelled. Returning to main menu.");
                return;
            }
            showDashboard();
        } catch (SQLException exception) {
            System.out.println("\nDatabase error: " + exception.getMessage());
            System.out.println("Check MySQL, database/schema.sql and your credentials.");
        }
    }

    private void setupFirstAdmin() throws SQLException {
        System.out.println("\n========== AEROVA FIRST-TIME ADMIN SETUP ==========");
        System.out.println("No admin account exists. Create the first administrator.");
        while (true) {
            System.out.print("Choose admin username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Choose password (minimum 8 characters): ");
            char[] password = scanner.nextLine().toCharArray();
            try {
                if (authService.createFirstAdmin(username, password)) {
                    System.out.println("Admin account created successfully. Please log in.");
                    return;
                }
                System.out.println("An admin account already exists. Continue to login.");
                return;
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private boolean login() throws SQLException {
        System.out.println("\n==============================================");
        System.out.println("             AEROVA ADMIN LOGIN");
        System.out.println("==============================================");
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Username (or 0 to exit): ");
            String username = scanner.nextLine().trim();
            if (username.equals("0")) {
                return false;
            }
            System.out.print("Password: ");
            char[] password = scanner.nextLine().toCharArray();
            if (authService.authenticate(username, password)) {
                System.out.println("\nLogin successful. Welcome, " + username + "!");
                return true;
            }
            System.out.println("Invalid username or password. Attempts left: "
                    + (3 - attempt));
        }
        System.out.println("Too many failed attempts. Returning to exit.");
        return false;
    }

    private void showDashboard() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n================================================");
            System.out.println("             AEROVA ADMIN DASHBOARD");
            System.out.println("================================================");
            System.out.println("1.  Flight and Aircraft Management");
            System.out.println("2.  Runway Scheduling and Allocation");
            System.out.println("3.  Emergency Flight Priority Management");
            System.out.println("4.  Gate Management");
            System.out.println("5.  Ground Crew Management");
            System.out.println("6.  Aircraft Movement Monitoring");
            System.out.println("7.  Ground Services Management");
            System.out.println("8.  Pilot Account Management");
            System.out.println("9.  Pilot Requests and Approvals");
            System.out.println("10. Operational Reports and Analytics");
            System.out.println("11. Notifications and Alerts");
            System.out.println("12. Logout");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1 -> new FlightMenu().showMenu();
                    case 2 -> notIntegrated("Runway Scheduling and Allocation");
                    case 3 -> {
                        System.out.println("\nEmergency and delayed flight priority is available in Flight Management.");
                        new FlightMenu().showMenu();
                    }
                    case 4 -> new GateMenu(scanner).showMenu();
                    case 5 -> showCrewMenu();
                    case 6 -> notIntegrated("Aircraft Movement Monitoring");
                    case 7 -> showGroundServicesMenu();
                    case 8 -> showPilotAccountMenu();
                    case 9 -> showPilotRequestsMenu();
                    case 10 -> {
                        System.out.println("\nOperational flight analytics are available in Flight Management.");
                        new FlightMenu().showMenu();
                    }
                    case 11 -> showAlerts();
                    case 12 -> {
                        System.out.println("Logged out successfully.");
                        loggedIn = false;
                    }
                    default -> System.out.println("Invalid choice. Select 1 to 12.");
                }
            } catch (RuntimeException exception) {
                System.out.println("Unable to open this module: " + exception.getMessage());
            }
        }
    }

    private void showCrewMenu() {
        CrewManager crewManager = new CrewManager();
        while (true) {
            System.out.println("\n========== GROUND CREW MANAGEMENT ==========");
            System.out.println("1. View all crew");
            System.out.println("2. Add crew member");
            System.out.println("3. Release assigned crew");
            System.out.println("0. Back to Admin Dashboard");
            System.out.print("Enter choice: ");
            int choice = readChoice();
            try {
                if (choice == 0) return;
                if (choice == 1) {
                    ArrayList<GroundCrew> crew = crewManager.getAllCrew();
                    if (crew.isEmpty()) System.out.println("No crew records found.");
                    for (GroundCrew member : crew) member.displayCrew();
                } else if (choice == 2) {
                    System.out.print("Crew ID: ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Crew name: ");
                    String name = scanner.nextLine().trim();
                    System.out.println("Skill: " + java.util.Arrays.toString(CrewSkill.values()));
                    System.out.print("Enter skill: ");
                    CrewSkill skill = CrewSkill.valueOf(scanner.nextLine().trim().toUpperCase());
                    crewManager.addCrew(new GroundCrew(id, name, skill));
                    System.out.println("Crew member added.");
                } else if (choice == 3) {
                    System.out.print("Crew ID: ");
                    crewManager.releaseCrew(scanner.nextLine().trim());
                    System.out.println("Crew member released.");
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (RuntimeException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void showGroundServicesMenu() {
        CrewManager crewManager = new CrewManager();
        ServiceManager serviceManager = new ServiceManager(crewManager);
        while (true) {
            System.out.println("\n========== GROUND SERVICES MANAGEMENT ==========");
            System.out.println("1. View all services");
            System.out.println("2. Create service for a flight");
            System.out.println("3. Assign crew to service");
            System.out.println("4. Start service");
            System.out.println("5. Complete service");
            System.out.println("0. Back to Admin Dashboard");
            System.out.print("Enter choice: ");
            int choice = readChoice();
            try {
                if (choice == 0) return;
                switch (choice) {
                    case 1 -> {
                        ArrayList<GroundService> services = serviceManager.getAllServices();
                        if (services.isEmpty()) System.out.println("No services found.");
                        for (GroundService service : services) service.displayService();
                    }
                    case 2 -> {
                        System.out.print("Flight ID: ");
                        String flightId = scanner.nextLine().trim();
                        System.out.println("Service type: " + java.util.Arrays.toString(ServiceType.values()));
                        System.out.print("Enter service type: ");
                        ServiceType type = ServiceType.valueOf(scanner.nextLine().trim().toUpperCase());
                        GroundService service = serviceManager.createService(flightId, type);
                        System.out.println("Service created: " + service.getServiceId());
                    }
                    case 3 -> {
                        System.out.print("Service ID: ");
                        String serviceId = scanner.nextLine().trim();
                        System.out.print("Crew ID: ");
                        String crewId = scanner.nextLine().trim();
                        serviceManager.assignCrewToService(serviceId, crewId);
                        System.out.println("Crew assigned successfully.");
                    }
                    case 4 -> {
                        System.out.print("Service ID: ");
                        serviceManager.startService(scanner.nextLine().trim());
                        System.out.println("Service started.");
                    }
                    case 5 -> {
                        System.out.print("Service ID: ");
                        serviceManager.completeService(scanner.nextLine().trim());
                        System.out.println("Service completed and crew released.");
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void showAlerts() {
        String sql = "SELECT alert_id, alert_type, alert_message, alert_priority, "
                + "created_at, is_resolved FROM operation_alerts ORDER BY created_at DESC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            System.out.println("\n========== NOTIFICATIONS AND ALERTS ==========");
            boolean found = false;
            while (result.next()) {
                found = true;
                System.out.println("----------------------------------------------");
                System.out.println("Alert ID: " + result.getInt("alert_id"));
                System.out.println("Type: " + result.getString("alert_type"));
                System.out.println("Priority: " + result.getString("alert_priority"));
                System.out.println("Message: " + result.getString("alert_message"));
                System.out.println("Created: " + result.getTimestamp("created_at"));
                System.out.println("Resolved: " + result.getBoolean("is_resolved"));
            }
            if (!found) System.out.println("No alerts found.");
        } catch (SQLException exception) {
            System.out.println("Could not load alerts: " + exception.getMessage());
        }
    }

    private int readChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private void showPilotAccountMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PILOT ACCOUNT MANAGEMENT ---");
            System.out.println("1. Create Pilot Account");
            System.out.println("2. View All Pilots");
            System.out.println("3. Assign Pilot to Flight");
            System.out.println("4. Activate / Deactivate Pilot");
            System.out.println("5. Back");
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createPilotAccount();
                    case "2" -> viewAllPilots();
                    case "3" -> assignPilotToFlight();
                    case "4" -> togglePilotStatus();
                    case "5" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | NumberFormatException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void createPilotAccount() throws SQLException {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("License Number: ");
        String license = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        if (username.isEmpty() || fullName.isEmpty() || license.isEmpty()) {
            System.out.println("Username, Full Name, and License Number are required.");
            return;
        }

        String userSql = "INSERT INTO users (username, full_name, role, is_active) VALUES (?, ?, 'PILOT', TRUE)";
        String profileSql = "INSERT INTO pilot_profiles (user_id, license_number, phone, email) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement userStmt = connection.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                userStmt.setString(1, username);
                userStmt.setString(2, fullName);
                userStmt.executeUpdate();
                try (ResultSet keys = userStmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        connection.rollback();
                        System.out.println("Failed to create pilot user.");
                        return;
                    }
                    int userId = keys.getInt(1);
                    try (PreparedStatement profStmt = connection.prepareStatement(profileSql)) {
                        profStmt.setInt(1, userId);
                        profStmt.setString(2, license);
                        profStmt.setString(3, phone);
                        profStmt.setString(4, email);
                        profStmt.executeUpdate();
                    }
                    connection.commit();
                    System.out.println("Pilot account created successfully! Pilot ID: " + userId);
                }
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private void viewAllPilots() throws SQLException {
        String sql = "SELECT u.user_id, u.username, u.full_name, u.is_active, "
                + "p.license_number, p.phone, p.email "
                + "FROM users u LEFT JOIN pilot_profiles p ON p.user_id = u.user_id "
                + "WHERE u.role = 'PILOT' ORDER BY u.user_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            System.out.println("\n--- REGISTERED PILOTS ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | Username: %s | Name: %s | License: %s | Active: %s%n",
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("license_number"),
                        rs.getBoolean("is_active") ? "YES" : "NO");
            }
            if (!found) {
                System.out.println("No pilot accounts found.");
            }
        }
    }

    private void assignPilotToFlight() throws SQLException {
        System.out.print("Enter Pilot ID: ");
        int pilotId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enter Flight ID: ");
        int flightId = Integer.parseInt(scanner.nextLine().trim());

        String sql = "INSERT INTO pilot_flight_assignments (pilot_id, flight_id, assignment_status) VALUES (?, ?, 'ACTIVE')";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pilotId);
            statement.setInt(2, flightId);
            statement.executeUpdate();
            System.out.println("Pilot #" + pilotId + " assigned to Flight #" + flightId + " successfully.");
        }
    }

    private void togglePilotStatus() throws SQLException {
        System.out.print("Enter Pilot ID: ");
        int pilotId = Integer.parseInt(scanner.nextLine().trim());
        String sql = "UPDATE users SET is_active = NOT is_active WHERE user_id = ? AND role = 'PILOT'";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pilotId);
            int updated = statement.executeUpdate();
            if (updated > 0) {
                System.out.println("Pilot #" + pilotId + " status toggled.");
            } else {
                System.out.println("Pilot #" + pilotId + " not found.");
            }
        }
    }

    private void showPilotRequestsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PILOT REQUESTS AND APPROVALS ---");
            System.out.println("1. View Pending Requests");
            System.out.println("2. View All Requests");
            System.out.println("3. Approve / Reject Request");
            System.out.println("4. Back");
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> viewPilotRequests(true);
                    case "2" -> viewPilotRequests(false);
                    case "3" -> processPilotRequest();
                    case "4" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | NumberFormatException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void viewPilotRequests(boolean pendingOnly) throws SQLException {
        String sql = "SELECT pr.request_id, COALESCE(u.username, CONCAT('Pilot #', pr.pilot_id)) AS username, "
                + "COALESCE(f.flight_number, CONCAT('Flight #', pr.flight_id)) AS flight_number, "
                + "pr.request_type, pr.requested_change, pr.priority, pr.status, pr.created_at "
                + "FROM pilot_requests pr "
                + "LEFT JOIN users u ON pr.pilot_id = u.user_id "
                + "LEFT JOIN flights f ON pr.flight_id = f.flight_id "
                + (pendingOnly ? "WHERE pr.status = 'PENDING' " : "")
                + "ORDER BY pr.created_at DESC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            System.out.println(pendingOnly ? "\n--- PENDING PILOT REQUESTS ---" : "\n--- ALL PILOT REQUESTS ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("Req #%d | Pilot: %s | Flight: %s | Type: %s | Priority: %s | Status: %s | Change: %s%n",
                        rs.getInt("request_id"),
                        rs.getString("username"),
                        rs.getString("flight_number"),
                        rs.getString("request_type"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getString("requested_change"));
            }
            if (!found) {
                System.out.println("No pilot requests found.");
            }
        }
    }

    private void processPilotRequest() throws SQLException {
        System.out.print("Enter Request ID: ");
        int requestId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Decision (APPROVED / REJECTED): ");
        String decision = scanner.nextLine().trim().toUpperCase();
        if (!decision.equals("APPROVED") && !decision.equals("REJECTED")) {
            System.out.println("Invalid decision. Enter APPROVED or REJECTED.");
            return;
        }
        System.out.print("Admin Remarks: ");
        String remarks = scanner.nextLine().trim();

        String updateSql = "UPDATE pilot_requests SET status = ?, admin_remarks = ?, reviewed_at = CURRENT_TIMESTAMP WHERE request_id = ?";
        String findSql = "SELECT pilot_id, request_type FROM pilot_requests WHERE request_id = ?";
        String notifSql = "INSERT INTO notifications (user_id, request_id, message, is_read) VALUES (?, ?, ?, FALSE)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                updateStmt.setString(1, decision);
                updateStmt.setString(2, remarks);
                updateStmt.setInt(3, requestId);
                if (updateStmt.executeUpdate() == 0) {
                    connection.rollback();
                    System.out.println("Request #" + requestId + " not found.");
                    return;
                }
            }
            try (PreparedStatement findStmt = connection.prepareStatement(findSql)) {
                findStmt.setInt(1, requestId);
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (rs.next()) {
                        int pilotId = rs.getInt("pilot_id");
                        String reqType = rs.getString("request_type");
                        String msg = "Your " + reqType + " request (#" + requestId + ") was " + decision
                                + (remarks.isEmpty() ? "." : ". Remarks: " + remarks);
                        try (PreparedStatement notifStmt = connection.prepareStatement(notifSql)) {
                            notifStmt.setInt(1, pilotId);
                            notifStmt.setInt(2, requestId);
                            notifStmt.setString(3, msg);
                            notifStmt.executeUpdate();
                        }
                    }
                }
            }
            connection.commit();
            System.out.println("Request #" + requestId + " marked as " + decision + " and pilot notified.");
        }
    }

    private void notIntegrated(String moduleName) {
        System.out.println("\n" + moduleName + " is listed in the admin dashboard,");
        System.out.println("but its implementation is not present in this repository branch yet.");
        System.out.println("No data has been changed.");
    }
}
