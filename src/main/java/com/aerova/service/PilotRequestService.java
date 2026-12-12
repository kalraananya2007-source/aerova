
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

        if (pilotId <= 0 || flightId <= 0) {
            throw new IllegalArgumentException("Invalid Pilot or Flight ID.");
        }

        if (requestType == null || requestType.isBlank()) {
            throw new IllegalArgumentException("Request type is required.");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("Request priority is required.");
        }

        List<PilotFlightSummary> flights =
                pilotRepository.findAssignedFlights(pilotId);

        boolean assigned = flights.stream()
                .anyMatch(flight -> flight.getFlightId() == flightId);

        if (!assigned) {
            throw new IllegalArgumentException(
                    "You are not assigned to this flight."
            );
        }

        PilotRequest request = new PilotRequest(
                pilotId,
                flightId,
                requestType.trim(),
                description.trim(),
                requestedChange == null ? null : requestedChange.trim(),
                priority
        );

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
