
package com.trafficcontroller;

import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.model.EmergencyVehicle;
import com.trafficcontroller.model.EmergencyVehicleType;
import com.trafficcontroller.service.EmergencyPriorityService;

public class TestEmergencyPriority {

    public static void main(String[] args) {

        // Create traffic controller
        TrafficController controller = new TrafficController();

        // Create emergency priority service
        EmergencyPriorityService emergencyService =
                new EmergencyPriorityService(controller);

        // Create ambulance approaching from East
        EmergencyVehicle ambulance =
                new EmergencyVehicle(
                        101,
                        EmergencyVehicleType.AMBULANCE,
                        "East"
                );

        // Give emergency priority
        emergencyService.giveEmergencyPriority(ambulance);

    }
}
