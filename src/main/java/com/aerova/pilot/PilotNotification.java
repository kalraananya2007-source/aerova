
package com.aerova.pilot;

import java.time.LocalDateTime;

public class PilotNotification {

    private int notificationId;
    private int userId;
    private int requestId;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    public PilotNotification(int userId, int requestId, String message) {
        this.userId = userId;
        this.requestId = requestId;
        this.message = message;
        this.read = false;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getUserId() {
        return userId;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
