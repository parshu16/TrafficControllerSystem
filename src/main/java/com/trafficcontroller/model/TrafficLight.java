package com.trafficcontroller.model;

public class TrafficLight {
    private int lightId;
    private String roadName;
    private TrafficLightState state;

    //Constructor
    public TrafficLight(int lightId,String roadName){
        this.lightId=lightId;
        this.roadName = roadName;
        this.state = TrafficLightState.RED;
    }

    // Getters
    public int getLightId() {
        return lightId;
    }
    public String getRoadName() {
        return roadName;
    }
    public TrafficLightState getState() {
        return state;
    }
    // Change traffic light state
    public void setState(TrafficLightState state) {
        this.state = state;
    }
}
