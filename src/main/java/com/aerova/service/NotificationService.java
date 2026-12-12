
package com.aerova.service;

import com.aerova.dao.NotificationRepository;
import com.aerova.pilot.PilotNotification;

import java.sql.SQLException;
import java.util.List;

public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService() {
        this(new NotificationRepository());
    }

    public NotificationService(NotificationRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Notification repository is required.");
        }
        this.repository = repository;
    }

    public List<PilotNotification> getMyNotifications(int pilotId)
            throws SQLException {

        if (pilotId <= 0) {
            throw new IllegalArgumentException("Invalid Pilot ID.");
        }

        return repository.findByUserId(pilotId);
    }

    public void markAsRead(int notificationId, int pilotId)
            throws SQLException {

        if (notificationId <= 0 || pilotId <= 0) {
            throw new IllegalArgumentException("Invalid notification or Pilot ID.");
        }

        repository.markAsRead(notificationId, pilotId);
    }
}
