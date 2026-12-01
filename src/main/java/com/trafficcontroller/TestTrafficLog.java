
package com.trafficcontroller;

import com.trafficcontroller.dao.TrafficLogDAO;

public class TestTrafficLog {

    public static void main(String[] args) {

        TrafficLogDAO dao = new TrafficLogDAO();

        dao.saveTrafficLog("North", "GREEN");
        dao.saveTrafficLog("South", "GREEN");
        dao.saveTrafficLog("East", "RED");
        dao.saveTrafficLog("West", "RED");

        System.out.println("Traffic log testing completed!");
    }
}
