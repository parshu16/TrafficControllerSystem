
package com.trafficcontroller;

import com.trafficcontroller.dao.EmergencyLogDAO;
import com.trafficcontroller.model.EmergencyLog;

import java.util.List;

public class TestEmergencyHistory {

    public static void main(String[] args) {

        EmergencyLogDAO dao = new EmergencyLogDAO();

        List<EmergencyLog> logs = dao.getAllEmergencyLogs();

        for (EmergencyLog log : logs) {

            System.out.println(
                    log.getEmergencyId() + " | " +
                            log.getVehicleId() + " | " +
                            log.getVehicleType() + " | " +
                            log.getRoadName() + " | " +
                            log.getRequestedAt()
            );
        }
    }
}
