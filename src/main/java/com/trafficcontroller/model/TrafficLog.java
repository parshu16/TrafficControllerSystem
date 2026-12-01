
package com.trafficcontroller.model;

import java.time.LocalDateTime;

public class TrafficLog {

    private int logId;
    private String roadName;
    private String signalState;
    private LocalDateTime changedAt;

    public TrafficLog(int logId, String roadName,
                      String signalState, LocalDateTime changedAt) {
        this.logId = logId;
        this.roadName = roadName;
        this.signalState = signalState;
        this.changedAt = changedAt;
    }

    public int getLogId() {
        return logId;
    }

    public String getRoadName() {
        return roadName;
    }

    public String getSignalState() {
        return signalState;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
