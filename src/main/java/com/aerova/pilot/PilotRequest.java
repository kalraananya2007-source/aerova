
package com.aerova.pilot;

import java.time.LocalDateTime;

public class PilotRequest {

    private int requestId;
    private int pilotId;
    private int flightId;
    private String flightNumber;
    private String requestType;
    private String description;
    private String requestedChange;
    private RequestPriority priority;
    private RequestStatus status;
    private String adminRemarks;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public PilotRequest(int pilotId, int flightId,
                        String requestType, String description,
                        String requestedChange,
                        RequestPriority priority) {

        this.pilotId = pilotId;
        this.flightId = flightId;
        this.requestType = requestType;
        this.description = description;
        this.requestedChange = requestedChange;
        this.priority = priority;
        this.status = RequestStatus.PENDING;
    }

    public int getRequestId() { return requestId; }
    public int getPilotId() { return pilotId; }
    public int getFlightId() { return flightId; }
    public String getFlightNumber() { return flightNumber; }
    public String getRequestType() { return requestType; }
    public String getDescription() { return description; }
    public String getRequestedChange() { return requestedChange; }
    public RequestPriority getPriority() { return priority; }
    public RequestStatus getStatus() { return status; }
    public String getAdminRemarks() { return adminRemarks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }

    public void setRequestId(int requestId) { this.requestId = requestId; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
