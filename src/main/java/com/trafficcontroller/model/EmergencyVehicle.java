
package com.trafficcontroller.model;

public class EmergencyVehicle {

    private int vehicleId;
    private EmergencyVehicleType vehicleType;
    private String roadName;

    public EmergencyVehicle(
            int vehicleId,
            EmergencyVehicleType vehicleType,
            String roadName) {

        this.vehicleId = vehicleId;
        this.vehicleType = vehicleType;
        this.roadName = roadName;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public EmergencyVehicleType getVehicleType() {
        return vehicleType;
    }

    public String getRoadName() {
        return roadName;
    }

}
