package com.aerova.service;

import com.aerova.dao.PilotRepository;
import com.aerova.pilot.PilotFlightSummary;
import com.aerova.pilot.PilotProfile;

import java.sql.SQLException;
import java.util.List;

/** Business layer for Pilot read-only profile and assigned-flight features. */
public class PilotService {
    private final PilotRepository repository;

    public PilotService() { this(new PilotRepository()); }

    public PilotService(PilotRepository repository) {
        if (repository == null) throw new IllegalArgumentException("Repository is required.");
        this.repository = repository;
    }

    public PilotProfile getMyProfile(int authenticatedPilotId) throws SQLException {
        requireValidPilotId(authenticatedPilotId);
        PilotProfile profile = repository.findProfile(authenticatedPilotId);
        if (profile == null) throw new SQLException("Pilot profile was not found or account is inactive.");
        return profile;
    }

    public List<PilotFlightSummary> getMyAssignedFlights(int authenticatedPilotId) throws SQLException {
        requireValidPilotId(authenticatedPilotId);
        return repository.findAssignedFlights(authenticatedPilotId);
    }

    private void requireValidPilotId(int pilotId) {
        if (pilotId <= 0) throw new IllegalArgumentException("A valid authenticated Pilot ID is required.");
    }
}
