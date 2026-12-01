
package com.trafficcontroller.controller;

import com.trafficcontroller.model.Road;
import com.trafficcontroller.model.TrafficLightState;

import java.util.ArrayList;
import java.util.List;

public class TrafficController {

    private List<Road> roads;

    public TrafficController() {
        roads = new ArrayList<>();

        roads.add(new Road(1, "North"));
        roads.add(new Road(2, "South"));
        roads.add(new Road(3, "East"));
        roads.add(new Road(4, "West"));
    }

    public void changeSignal(String roadName, TrafficLightState state) {

        for (Road road : roads) {

            if (road.getRoadName().equalsIgnoreCase(roadName)) {

                road.getTrafficLight().setState(state);

                System.out.println(
                        road.getRoadName() + " signal changed to " + state
                );

                return;
            }
        }

        System.out.println("Road not found!");
    }

    public void displayTrafficStatus() {

        for (Road road : roads) {

            System.out.println(
                    road.getRoadName() + " : " +
                            road.getTrafficLight().getState()
            );
        }
    }
}
