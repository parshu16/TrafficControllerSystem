
package com.trafficcontroller;

import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.model.EmergencyVehicle;
import com.trafficcontroller.model.EmergencyVehicleType;
import com.trafficcontroller.service.TrafficSimulationService;

public class TestEmergencyIntegration {

    public static void main(String[] args) throws InterruptedException {

        TrafficController controller = new TrafficController();

        TrafficSimulationService simulation =
                new TrafficSimulationService(controller);

        // Start normal traffic
        simulation.startSimulation();

        // Wait 5 seconds
        Thread.sleep(5000);

        // Create ambulance approaching from East
        EmergencyVehicle ambulance =
                new EmergencyVehicle(
                        101,
                        EmergencyVehicleType.AMBULANCE,
                        "East"
                );

        // Request emergency priority
        simulation.requestEmergencyPriority(ambulance);

        // Allow emergency sequence to finish
        Thread.sleep(15000);

        // Stop simulation
        simulation.stopSimulation();
    }
}
