
package com.aerova.dao;

import com.aerova.pilot.PilotNotification;
import com.aerova.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    public void saveNotification(PilotNotification notification)
            throws SQLException {

        String sql = """
            INSERT INTO notifications
            (user_id, request_id, message, is_read)
            VALUES (?, ?, ?, FALSE)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, notification.getUserId());

            if (notification.getRequestId() > 0) {
                statement.setInt(2, notification.getRequestId());
            } else {
                statement.setNull(2, Types.INTEGER);
            }

            statement.setString(3, notification.getMessage());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    notification.setNotificationId(keys.getInt(1));
                }
            }
        }
    }

    public List<PilotNotification> findByUserId(int userId)
            throws SQLException {

        List<PilotNotification> notifications = new ArrayList<>();

        String sql = """
            SELECT notification_id, user_id, request_id,
                   message, is_read, created_at
            FROM notifications
            WHERE user_id = ?
            ORDER BY created_at DESC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    int requestId = rs.getInt("request_id");

                    if (rs.wasNull()) {
                        requestId = 0;
                    }

                    PilotNotification notification =
                            new PilotNotification(
                                    rs.getInt("user_id"),
                                    requestId,
                                    rs.getString("message")
                            );

                    notification.setNotificationId(
                            rs.getInt("notification_id"));

                    notification.setRead(
                            rs.getBoolean("is_read"));

                    Timestamp createdAt = rs.getTimestamp("created_at");

                    if (createdAt != null) {
                        notification.setCreatedAt(
                                createdAt.toLocalDateTime());
                    }

                    notifications.add(notification);
                }
            }
        }

        return notifications;
    }

    public void markAsRead(int notificationId, int userId)
            throws SQLException {

        String sql = """
            UPDATE notifications
            SET is_read = TRUE
            WHERE notification_id = ?
              AND user_id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);
            statement.setInt(2, userId);

            statement.executeUpdate();
        }
    }
}
