
package com.trafficcontroller.model;

public class Road {

    private int roadId;
    private String roadName;
    private TrafficLight trafficLight;

    public Road(int roadId, String roadName) {
        this.roadId = roadId;
        this.roadName = roadName;
        this.trafficLight = new TrafficLight(roadId, roadName);
    }

    public int getRoadId() {
        return roadId;
    }

    public String getRoadName() {
        return roadName;
    }

    public TrafficLight getTrafficLight() {
        return trafficLight;
    }
}
