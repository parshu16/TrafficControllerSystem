package com.trafficcontroller;
import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.service.TrafficSimulationService;
public class TestSimulation {

    public static void main(String[] args) throws InterruptedException {

        TrafficController controller = new TrafficController();

        TrafficSimulationService simulation =
                new TrafficSimulationService(controller);

        simulation.startSimulation();

        // Run simulation for 30 seconds
        Thread.sleep(30000);

        simulation.stopSimulation();
    }
}
