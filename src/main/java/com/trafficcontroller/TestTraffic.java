
package com.trafficcontroller;

import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.model.TrafficLightState;

public class TestTraffic {

    public static void main(String[] args) {

        TrafficController controller = new TrafficController();

        System.out.println("INITIAL TRAFFIC STATUS");

        controller.displayTrafficStatus();

        System.out.println("\nCHANGING NORTH SIGNAL");

        controller.changeSignal("North", TrafficLightState.GREEN);
        System.out.println("\n Changing EAST Signal to YELLOW");
        controller.changeSignal("East",TrafficLightState.YELLOW);

        System.out.println("\n Changing WEST Signal to GREEN");
        controller.changeSignal("WEST",TrafficLightState.GREEN);

        System.out.println("\nUPDATED TRAFFIC STATUS");

        controller.displayTrafficStatus();
    }
}
