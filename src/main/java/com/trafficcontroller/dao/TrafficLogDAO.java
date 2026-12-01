
package com.trafficcontroller.dao;

import com.trafficcontroller.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.trafficcontroller.model.TrafficLog;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TrafficLogDAO {


    public List<TrafficLog> getAllTrafficLogs() {

        List<TrafficLog> logs = new ArrayList<>();

        String sql = "SELECT * FROM traffic_logs ORDER BY log_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                int logId = resultSet.getInt("log_id");
                String roadName = resultSet.getString("road_name");
                String signalState = resultSet.getString("signal_state");

                Timestamp timestamp = resultSet.getTimestamp("changed_at");
                LocalDateTime changedAt = timestamp.toLocalDateTime();

                TrafficLog log = new TrafficLog(
                        logId, roadName, signalState, changedAt
                );

                logs.add(log);
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve traffic logs!");
            e.printStackTrace();
        }

        return logs;
    }

    public void saveTrafficLog(String roadName, String signalState) {

        String sql = "INSERT INTO traffic_logs (road_name, signal_state) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roadName);
            statement.setString(2, signalState);

            statement.executeUpdate();

            System.out.println("Traffic log saved: "
                    + roadName + " - " + signalState);

        } catch (SQLException e) {
            System.out.println("Failed to save traffic log!");
            e.printStackTrace();
        }
    }
}
