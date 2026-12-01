
package com.trafficcontroller.service;

import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.model.EmergencyVehicle;
import com.trafficcontroller.model.TrafficLightState;

public class EmergencyPriorityService {

    private TrafficController controller;

    public EmergencyPriorityService(TrafficController controller) {
        this.controller = controller;
    }

    public void giveEmergencyPriority(EmergencyVehicle vehicle) {

        String road = vehicle.getRoadName();

        System.out.println(
                "\nEMERGENCY VEHICLE DETECTED!"
        );

        System.out.println(
                "Vehicle Type: " + vehicle.getVehicleType()
        );

        System.out.println(
                "Vehicle ID: " + vehicle.getVehicleId()
        );

        System.out.println(
                "Approaching Road: " + road
        );

        // Make all signals RED first
        controller.changeSignal("North", TrafficLightState.RED);
        controller.changeSignal("South", TrafficLightState.RED);
        controller.changeSignal("East", TrafficLightState.RED);
        controller.changeSignal("West", TrafficLightState.RED);

        // Give GREEN to emergency vehicle road
        controller.changeSignal(road, TrafficLightState.GREEN);

        System.out.println(
                "Emergency priority granted to " + road
        );

        controller.displayTrafficStatus();
    }
}
