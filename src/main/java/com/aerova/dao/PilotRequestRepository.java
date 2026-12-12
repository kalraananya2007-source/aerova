
package com.aerova.dao;

import com.aerova.pilot.PilotRequest;
import com.aerova.pilot.RequestPriority;
import com.aerova.pilot.RequestStatus;
import com.aerova.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PilotRequestRepository {

    public int saveRequest(PilotRequest request) throws SQLException {
        String sql = """
            INSERT INTO pilot_requests
            (pilot_id, flight_id, request_type, description,
             requested_change, priority, status)
            VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, request.getPilotId());
            statement.setInt(2, request.getFlightId());
            statement.setString(3, request.getRequestType());
            statement.setString(4, request.getDescription());
            statement.setString(5, request.getRequestedChange());
            statement.setString(6, request.getPriority().name());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Request could not be saved.");
    }

    public List<PilotRequest> findRequestsByPilot(int pilotId)
            throws SQLException {

        List<PilotRequest> requests = new ArrayList<>();

        String sql = """
            SELECT pr.*, f.flight_number
            FROM pilot_requests pr
            JOIN flights f ON pr.flight_id = f.flight_id
            WHERE pr.pilot_id = ?
            ORDER BY pr.created_at DESC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, pilotId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    PilotRequest request = new PilotRequest(
                            rs.getInt("pilot_id"),
                            rs.getInt("flight_id"),
                            rs.getString("request_type"),
                            rs.getString("description"),
                            rs.getString("requested_change"),
                            RequestPriority.valueOf(rs.getString("priority"))
                    );

                    request.setRequestId(rs.getInt("request_id"));
                    request.setFlightNumber(rs.getString("flight_number"));
                    request.setStatus(
                            RequestStatus.valueOf(rs.getString("status"))
                    );
                    request.setAdminRemarks(rs.getString("admin_remarks"));

                    Timestamp created = rs.getTimestamp("created_at");
                    if (created != null) {
                        request.setCreatedAt(created.toLocalDateTime());
                    }

                    Timestamp reviewed = rs.getTimestamp("reviewed_at");
                    if (reviewed != null) {
                        request.setReviewedAt(reviewed.toLocalDateTime());
                    }

                    requests.add(request);
                }
            }
        }

        return requests;
    }
}
