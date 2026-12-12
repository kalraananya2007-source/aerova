
package com.aerova.ui;
import com.aerova.pilot.PilotFlightSummary;
import com.aerova.pilot.PilotNotification;
import com.aerova.pilot.PilotProfile;
import com.aerova.pilot.PilotRequest;
import com.aerova.pilot.RequestPriority;
import com.aerova.service.NotificationService;
import com.aerova.service.PilotRequestService;
import com.aerova.service.PilotService;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class PilotMenu {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private final int authenticatedPilotId;
    private final PilotService pilotService;
    private final PilotRequestService requestService;
    private final Scanner scanner;
    private final NotificationService notificationService =
        new NotificationService();

    public PilotMenu(int authenticatedPilotId) {
        this(authenticatedPilotId, new PilotService(),
                new PilotRequestService(), new Scanner(System.in));
    }

    public PilotMenu(int authenticatedPilotId,
                     PilotService pilotService,
                     Scanner scanner) {
        this(authenticatedPilotId, pilotService,
                new PilotRequestService(), scanner);
    }

    public PilotMenu(int authenticatedPilotId,
                     PilotService pilotService,
                     PilotRequestService requestService,
                     Scanner scanner) {

        if (authenticatedPilotId <= 0) {
            throw new IllegalArgumentException("Invalid Pilot ID.");
        }

        this.authenticatedPilotId = authenticatedPilotId;
        this.pilotService = pilotService;
        this.requestService = requestService;
        this.scanner = scanner;
    }

    public void showMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== AEROVA | PILOT DASHBOARD ==========");
            System.out.println("1. My Profile");
            System.out.println("2. My Flight Assignments");
            System.out.println("3. View Flight Schedule and Status");
            System.out.println("4. View Assigned Runway and Gate");
            System.out.println("5. Submit Request to Admin");
            System.out.println("6. Track My Requests");
            System.out.println("7. Notifications");
            System.out.println("8. Logout");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {

                    case "1" -> showProfile();

                    case "2", "3" -> showFlights(false);

                    case "4" -> showFlights(true);

                    case "5" -> submitRequest();

                    case "6" -> trackMyRequests();

                    case "7" -> showNotifications();

                    case "8" -> running = false;

                    default -> System.out.println(
                            "Invalid option. Please try again.");
                }

            } catch (SQLException | IllegalArgumentException ex) {

                System.out.println(
                        "Unable to complete this action: " + ex.getMessage());
            }
        }

        System.out.println("Pilot logged out.");
    }

    private void showProfile() throws SQLException {

        PilotProfile p = pilotService.getMyProfile(authenticatedPilotId);

        System.out.println("\n--- MY PROFILE ---");
        System.out.println("Name        : " + p.getFullName());
        System.out.println("Username    : " + p.getUsername());
        System.out.println("License No. : " + p.getLicenseNumber());
        System.out.println("Phone       : " + valueOrNA(p.getPhone()));
        System.out.println("Email       : " + valueOrNA(p.getEmail()));
    }

    private void showFlights(boolean allocationsOnly)
            throws SQLException {

        List<PilotFlightSummary> flights =
                pilotService.getMyAssignedFlights(authenticatedPilotId);

        if (flights.isEmpty()) {
            System.out.println("No active flight assignments found.");
            return;
        }

        System.out.println("\n--- MY ASSIGNED FLIGHTS ---");

        for (PilotFlightSummary f : flights) {

            System.out.println("--------------------------------------------");

            System.out.println("Flight    : " + f.getFlightNumber()
                    + " (ID: " + f.getFlightId() + ")");

            if (!allocationsOnly) {

                System.out.println("Airline   : " + valueOrNA(f.getAirline()));
                System.out.println("Type      : " + f.getFlightType());

                System.out.println("Scheduled : "
                        + (f.getScheduledTime() == null
                        ? "N/A"
                        : f.getScheduledTime().format(DATE_FORMAT)));

                System.out.println("Status    : " + f.getFlightStatus());
            }

            System.out.println("Runway    : " + valueOrNA(f.getRunwayCode()));
            System.out.println("Gate      : " + valueOrNA(f.getGateCode()));
        }
    }

    private void submitRequest() throws SQLException {

        System.out.println("\n========== SUBMIT REQUEST ==========");

        List<PilotFlightSummary> flights =
                pilotService.getMyAssignedFlights(authenticatedPilotId);

        if (flights.isEmpty()) {
            System.out.println("You have no active flight assignments.");
            return;
        }

        System.out.println("Your assigned flights:");

        for (PilotFlightSummary flight : flights) {
            System.out.println(
                    flight.getFlightId() + " - " + flight.getFlightNumber());
        }

        System.out.print("Enter Flight ID: ");

        int flightId;

        try {
            flightId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("Please enter a valid Flight ID.");
            return;
        }

        System.out.println("\nRequest Types:");
        System.out.println("1. Runway Change");
        System.out.println("2. Gate Change");
        System.out.println("3. Flight Reschedule");
        System.out.println("4. Aircraft Change");
        System.out.println("5. Taxiway Route Change");
        System.out.println("6. Ground Service");
        System.out.println("7. Emergency / Operational Issue");
        System.out.println("8. Other");

        System.out.print("Select request type: ");

        String requestType;

        switch (scanner.nextLine().trim()) {
            case "1" -> requestType = "RUNWAY_CHANGE";
            case "2" -> requestType = "GATE_CHANGE";
            case "3" -> requestType = "FLIGHT_RESCHEDULE";
            case "4" -> requestType = "AIRCRAFT_CHANGE";
            case "5" -> requestType = "TAXIWAY_ROUTE_CHANGE";
            case "6" -> requestType = "GROUND_SERVICE";
            case "7" -> requestType = "EMERGENCY_OPERATIONAL_ISSUE";
            case "8" -> requestType = "OTHER";
            default -> {
                System.out.println("Invalid request type.");
                return;
            }
        }

        System.out.print("Enter request description/reason: ");
        String description = scanner.nextLine().trim();

        if (description.isBlank()) {
            System.out.println("Description cannot be empty.");
            return;
        }

        System.out.print("Enter requested change: ");
        String requestedChange = scanner.nextLine().trim();

        System.out.println("\nSelect Priority:");
        System.out.println("1. NORMAL");
        System.out.println("2. URGENT");

        System.out.print("Choose priority: ");

        RequestPriority priority;

        switch (scanner.nextLine().trim()) {
            case "1" -> priority = RequestPriority.NORMAL;
            case "2" -> priority = RequestPriority.URGENT;
            default -> {
                System.out.println("Invalid priority.");
                return;
            }
        }

        int requestId = requestService.submitRequest(
                authenticatedPilotId,
                flightId,
                requestType,
                description,
                requestedChange,
                priority
        );

        System.out.println("\nRequest submitted successfully!");
        System.out.println("Request ID : " + requestId);
        System.out.println("Status     : PENDING");
        System.out.println("Priority   : " + priority);
    }

    private void trackMyRequests() throws SQLException {

        System.out.println("\n========== MY REQUESTS ==========");

        List<PilotRequest> requests =
                requestService.getMyRequests(authenticatedPilotId);

        if (requests.isEmpty()) {
            System.out.println("You have not submitted any requests yet.");
            return;
        }

        for (PilotRequest request : requests) {

            System.out.println("--------------------------------------------");

            System.out.println("Request ID : " + request.getRequestId());
            System.out.println("Flight     : " + request.getFlightNumber());
            System.out.println("Type       : " + request.getRequestType());
            System.out.println("Priority   : " + request.getPriority());
            System.out.println("Status     : " + request.getStatus());

            System.out.println("Reason     : " + request.getDescription());

            System.out.println("Requested Change : "
                    + valueOrNA(request.getRequestedChange()));

            System.out.println("Admin Remarks    : "
                    + valueOrNA(request.getAdminRemarks()));

            System.out.println("Created At : "
                    + (request.getCreatedAt() == null
                    ? "N/A"
                    : request.getCreatedAt().format(DATE_FORMAT)));

            System.out.println("Reviewed At: "
                    + (request.getReviewedAt() == null
                    ? "Not reviewed yet"
                    : request.getReviewedAt().format(DATE_FORMAT)));
        }
    }
private void showNotifications() throws SQLException {

    System.out.println("\n========== MY NOTIFICATIONS ==========");

    List<PilotNotification> notifications =
            notificationService.getMyNotifications(authenticatedPilotId);

    if (notifications.isEmpty()) {
        System.out.println("You have no notifications.");
        return;
    }

    for (PilotNotification notification : notifications) {

        System.out.println("--------------------------------------");

        System.out.println("Notification ID : "
                + notification.getNotificationId());

        System.out.println("Message         : "
                + notification.getMessage());

        System.out.println("Status          : "
                + (notification.isRead() ? "READ" : "UNREAD"));

        System.out.println("Created At      : "
                + (notification.getCreatedAt() == null
                ? "N/A"
                : notification.getCreatedAt().format(DATE_FORMAT)));

        if (!notification.isRead()) {
            notificationService.markAsRead(
                    notification.getNotificationId(),
                    authenticatedPilotId
            );
        }
    }

    System.out.println("--------------------------------------");
}
    private String valueOrNA(String value) {

        return value == null || value.isBlank()
                ? "Not assigned / unavailable"
                : value;
    }
}
