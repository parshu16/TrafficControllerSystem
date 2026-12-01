
package com.trafficcontroller.model;

import java.time.LocalDateTime;

public class EmergencyLog {

    private int emergencyId;
    private int vehicleId;
    private String vehicleType;
    private String roadName;
    private LocalDateTime requestedAt;

    public EmergencyLog(int emergencyId, int vehicleId,
                        String vehicleType, String roadName,
                        LocalDateTime requestedAt) {
        this.emergencyId = emergencyId;
        this.vehicleId = vehicleId;
        this.vehicleType = vehicleType;
        this.roadName = roadName;
        this.requestedAt = requestedAt;
    }

    public int getEmergencyId() {
        return emergencyId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getRoadName() {
        return roadName;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }
}