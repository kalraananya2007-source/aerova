
package com.aerova.service;

import com.aerova.dao.PilotRepository;
import com.aerova.dao.PilotRequestRepository;
import com.aerova.pilot.PilotFlightSummary;
import com.aerova.pilot.PilotRequest;
import com.aerova.pilot.RequestPriority;
import java.sql.SQLException;
import java.util.List;

public class PilotRequestService {

    private final PilotRepository pilotRepository;
    private final PilotRequestRepository requestRepository;

    public PilotRequestService() {
        this(new PilotRepository(), new PilotRequestRepository());
    }

    public PilotRequestService(
            PilotRepository pilotRepository,
            PilotRequestRepository requestRepository) {

        this.pilotRepository = pilotRepository;
        this.requestRepository = requestRepository;
    }

    public int submitRequest(
            int pilotId,
            int flightId,
            String requestType,
            String description,
            String requestedChange,
            RequestPriority priority) throws SQLException {

        // Validate Pilot ID and Flight ID.
        if (pilotId <= 0 || flightId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid Pilot or Flight ID.");
        }

        // Validate request type.
        if (requestType == null
                || !requestType.trim().equalsIgnoreCase("GATE_CHANGE")) {

            throw new IllegalArgumentException(
                    "Only GATE_CHANGE requests are supported.");
        }

        // Validate description.
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description is required.");
        }

        // Validate requested Gate Code.
        if (requestedChange == null || requestedChange.isBlank()) {
            throw new IllegalArgumentException(
                    "Requested Gate Code is required.");
        }

        // Validate priority.
        if (priority == null) {
            throw new IllegalArgumentException(
                    "Request priority is required.");
        }

        // Get flights assigned to this pilot.
        List<PilotFlightSummary> flights =
                pilotRepository.findAssignedFlights(pilotId);

        // Check whether the selected flight belongs to this pilot.
        boolean assigned = flights.stream()
                .anyMatch(flight -> flight.getFlightId() == flightId);

        if (!assigned) {
            throw new IllegalArgumentException(
                    "You are not assigned to this flight.");
        }

        // Create the Gate Change request object.
        PilotRequest request = new PilotRequest(
                pilotId,
                flightId,
                "GATE_CHANGE",
                description.trim(),
                requestedChange.trim().toUpperCase(),
                priority
        );

        // Save the request in the database.
        return requestRepository.saveRequest(request);
    }

    public List<PilotRequest> getMyRequests(int pilotId)
            throws SQLException {

        if (pilotId <= 0) {
            throw new IllegalArgumentException("Invalid Pilot ID.");
        }

        return requestRepository.findRequestsByPilot(pilotId);
    }
}
