package com.aerova.pilot;

import java.time.LocalDateTime;

/** Flight information visible to a Pilot assigned to that flight. */
public class PilotFlightSummary {
    private final int flightId;
    private final String flightNumber;
    private final String airline;
    private final String flightType;
    private final LocalDateTime scheduledTime;
    private final String flightStatus;
    private final String runwayCode;
    private final String gateCode;

    public PilotFlightSummary(int flightId, String flightNumber, String airline,
            String flightType, LocalDateTime scheduledTime, String flightStatus,
            String runwayCode, String gateCode) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.flightType = flightType;
        this.scheduledTime = scheduledTime;
        this.flightStatus = flightStatus;
        this.runwayCode = runwayCode;
        this.gateCode = gateCode;
    }

    public int getFlightId() { return flightId; }
    public String getFlightNumber() { return flightNumber; }
    public String getAirline() { return airline; }
    public String getFlightType() { return flightType; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public String getFlightStatus() { return flightStatus; }
    public String getRunwayCode() { return runwayCode; }
    public String getGateCode() { return gateCode; }
}
