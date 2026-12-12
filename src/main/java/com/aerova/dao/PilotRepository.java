package com.aerova.dao;

import com.aerova.pilot.PilotFlightSummary;
import com.aerova.pilot.PilotProfile;
import com.aerova.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Database queries restricted to the authenticated Pilot's own records. */
public class PilotRepository {

    public PilotProfile findProfile(int pilotId) throws SQLException {
        String sql = "SELECT u.user_id, u.username, u.full_name, " +
                "p.license_number, p.phone, p.email " +
                "FROM users u JOIN pilot_profiles p ON p.user_id = u.user_id " +
                "WHERE u.user_id = ? AND u.role = 'PILOT' AND u.is_active = TRUE";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pilotId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new PilotProfile(rs.getInt("user_id"), rs.getString("username"),
                        rs.getString("full_name"), rs.getString("license_number"),
                        rs.getString("phone"), rs.getString("email"));
            }
        }
    }

    public List<PilotFlightSummary> findAssignedFlights(int pilotId) throws SQLException {
        String sql = "SELECT f.flight_id, f.flight_number, f.airline, f.flight_type, " +
                "f.scheduled_time, f.flight_status, " +
                "(SELECT r.runway_code FROM runway_assignments ra " +
                " JOIN runways r ON r.runway_id = ra.runway_id " +
                " WHERE ra.flight_id = f.flight_id AND ra.assignment_status IN ('SCHEDULED','ACTIVE') " +
                " ORDER BY ra.start_time DESC LIMIT 1) AS runway_code, " +
                "(SELECT g.gate_code FROM gate_assignments ga " +
                " JOIN gates g ON g.gate_id = ga.gate_id " +
                " WHERE ga.flight_id = f.flight_id AND ga.assignment_status IN ('SCHEDULED','ACTIVE') " +
                " ORDER BY ga.assigned_from DESC LIMIT 1) AS gate_code " +
                "FROM pilot_flight_assignments pfa " +
                "JOIN users u ON u.user_id = pfa.pilot_id " +
                "JOIN flights f ON f.flight_id = pfa.flight_id " +
                "WHERE pfa.pilot_id = ? AND pfa.assignment_status = 'ACTIVE' " +
                "AND u.role = 'PILOT' AND u.is_active = TRUE " +
                "ORDER BY f.scheduled_time";

        List<PilotFlightSummary> flights = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pilotId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp scheduled = rs.getTimestamp("scheduled_time");
                    flights.add(new PilotFlightSummary(
                            rs.getInt("flight_id"), rs.getString("flight_number"),
                            rs.getString("airline"), rs.getString("flight_type"),
                            scheduled == null ? null : scheduled.toLocalDateTime(),
                            rs.getString("flight_status"), rs.getString("runway_code"),
                            rs.getString("gate_code")));
                }
            }
        }
        return flights;
    }
}
