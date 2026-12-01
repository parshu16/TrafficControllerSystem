
package com.trafficcontroller.dao;

import com.trafficcontroller.util.DBConnection;
import com.trafficcontroller.model.EmergencyLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmergencyLogDAO {

    public void saveEmergencyLog(
            com.trafficcontroller.model.EmergencyVehicle vehicle) {

        String sql = "INSERT INTO emergency_logs " +
                "(vehicle_id, vehicle_type, road_name) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, vehicle.getVehicleId());
            statement.setString(2, vehicle.getVehicleType().toString());
            statement.setString(3, vehicle.getRoadName());

            statement.executeUpdate();

            System.out.println("Emergency request saved in database!");

        } catch (SQLException e) {
            System.out.println("Failed to save emergency request!");
            e.printStackTrace();
        }
    }

    public List<EmergencyLog> getAllEmergencyLogs() {

        List<EmergencyLog> logs = new ArrayList<>();

        String sql = "SELECT * FROM emergency_logs " +
                "ORDER BY emergency_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                int emergencyId =
                        resultSet.getInt("emergency_id");

                int vehicleId =
                        resultSet.getInt("vehicle_id");

                String vehicleType =
                        resultSet.getString("vehicle_type");

                String roadName =
                        resultSet.getString("road_name");

                Timestamp timestamp =
                        resultSet.getTimestamp("requested_at");

                LocalDateTime requestedAt =
                        timestamp.toLocalDateTime();

                EmergencyLog log = new EmergencyLog(
                        emergencyId,
                        vehicleId,
                        vehicleType,
                        roadName,
                        requestedAt
                );

                logs.add(log);
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve emergency logs!");
            e.printStackTrace();
        }

        return logs;
    }
}
