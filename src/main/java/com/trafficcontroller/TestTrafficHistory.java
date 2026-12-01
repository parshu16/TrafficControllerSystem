package com.trafficcontroller;

import com.trafficcontroller.dao.TrafficLogDAO;
import com.trafficcontroller.model.TrafficLog;

import java.util.List;

public class TestTrafficHistory {

    public static void main(String[] args) {

        TrafficLogDAO dao = new TrafficLogDAO();

        List<TrafficLog> logs = dao.getAllTrafficLogs();

        for (TrafficLog log : logs) {
            System.out.println(
                    log.getLogId() + " | " +
                            log.getRoadName() + " | " +
                            log.getSignalState() + " | " +
                            log.getChangedAt()
            );
        }
    }
}