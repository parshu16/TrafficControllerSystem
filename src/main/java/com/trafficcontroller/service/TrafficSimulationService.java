
package com.trafficcontroller.service;
import com.trafficcontroller.dao.EmergencyLogDAO;
import com.trafficcontroller.dao.TrafficLogDAO;
import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.model.TrafficLightState;
import com.trafficcontroller.model.EmergencyVehicle;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

import java.util.function.Consumer;
public class TrafficSimulationService {

    private Consumer<Boolean> emergencyStatusListener;
    private boolean emergencyRequestPending = false;

    private IntConsumer countdownListener;

    private TrafficController controller;
    private TrafficLogDAO trafficLogDAO = new TrafficLogDAO();
    private EmergencyLogDAO emergencyLogDAO = new EmergencyLogDAO();
    private ScheduledExecutorService scheduler;

    private ScheduledFuture<?> emergencyCountdownTask;

    private int elapsedSeconds = 0;
    private int lastPhase = -1;

    private boolean running = false;
    private boolean emergencyActive = false;

    private BiConsumer<String, TrafficLightState> signalListener;

    public void setEmergencyStatusListener(Consumer<Boolean> listener) {
        this.emergencyStatusListener = listener;
    }

    public TrafficSimulationService(TrafficController controller) {
        this.controller = controller;
    }

    public void setCountdownListener(IntConsumer listener) {
        this.countdownListener = listener;
    }

    public void setSignalListener(
            BiConsumer<String, TrafficLightState> listener) {
        this.signalListener = listener;
    }

    // Start normal traffic simulation
    public void startSimulation() {

        if (running) {
            return;
        }

        running = true;
        emergencyActive = false;
        elapsedSeconds = 0;
        lastPhase = -1;

        scheduler = Executors.newSingleThreadScheduledExecutor();

        System.out.println("Traffic simulation started!");

        scheduler.scheduleAtFixedRate(() -> {

            // Pause normal simulation during emergency
            if (emergencyActive) {
                return;
            }

            int phase = elapsedSeconds % 26;

            // Calculate remaining seconds
            int remainingSeconds;

            if (phase < 10) {
                remainingSeconds = 10 - phase;
            } else if (phase < 13) {
                remainingSeconds = 13 - phase;
            } else if (phase < 23) {
                remainingSeconds = 23 - phase;
            } else {
                remainingSeconds = 26 - phase;
            }

            if (countdownListener != null) {
                countdownListener.accept(remainingSeconds);
            }

            // Identify current phase
            int currentPhase;

            if (phase < 10) {
                currentPhase = 0;
            } else if (phase < 13) {
                currentPhase = 1;
            } else if (phase < 23) {
                currentPhase = 2;
            } else {
                currentPhase = 3;
            }

            // Change signals only when phase changes
            if (currentPhase != lastPhase) {

                changeTrafficSignals(phase);

                lastPhase = currentPhase;
            }

            elapsedSeconds++;

        }, 0, 1, TimeUnit.SECONDS);
    }

    // Emergency vehicle priority
    public synchronized boolean requestEmergencyPriority(EmergencyVehicle vehicle) {


        if (!running) {
            System.out.println(
                    "Start normal simulation before requesting emergency priority."
            );
            return false;
        }
        if (vehicle == null) {
            return false;
        }
//        if (!running || vehicle == null) {
//            return false;
//        }

        if (emergencyRequestPending || emergencyActive) {
            System.out.println("Emergency request rejected! Another emergency is in progress.");
            return false;
        }

        emergencyRequestPending = true;

        String road = vehicle.getRoadName();

        if (road == null ||
                !(road.equalsIgnoreCase("North") ||
                        road.equalsIgnoreCase("South") ||
                        road.equalsIgnoreCase("East") ||
                        road.equalsIgnoreCase("West"))) {

            System.out.println("Invalid road name!");
            emergencyRequestPending=false;
            return false;
        }

        // Use standard road name
        if (road.equalsIgnoreCase("North")) road = "North";
        else if (road.equalsIgnoreCase("South")) road = "South";
        else if (road.equalsIgnoreCase("East")) road = "East";
        else road = "West";

        final String emergencyRoad = road;

        scheduler.execute(() -> {

            if (!running || emergencyActive) {
                System.out.println(
                        "Emergency request cannot be processed now."
                );
                return;
            }

            emergencyActive = true;

            if (emergencyStatusListener != null) {
                emergencyStatusListener.accept(true);
            }
            // Save emergency vehicle details in MySQL
            emergencyLogDAO.saveEmergencyLog(vehicle);

            System.out.println("\nEMERGENCY VEHICLE DETECTED!");
            System.out.println(
                    "Vehicle Type: " + vehicle.getVehicleType()
            );
            System.out.println(
                    "Vehicle ID: " + vehicle.getVehicleId()
            );
            System.out.println(
                    "Approaching Road: " + emergencyRoad
            );

            // Step 1: All signals RED
            setAllRed();

            if (countdownListener != null) {
                countdownListener.accept(0);
            }

            System.out.println(
                    "All signals RED. Preparing emergency clearance..."
            );

            // Step 2: Give emergency road GREEN after 1 second
            scheduler.schedule(() -> {

                if (!running || !emergencyActive) {
                    return;
                }

                updateSignal(
                        emergencyRoad,
                        TrafficLightState.GREEN
                );

                System.out.println(
                        "Emergency priority granted to " + emergencyRoad
                );

                // Display initial emergency countdown
                if (countdownListener != null) {
                    countdownListener.accept(10);
                }

                // Step 3: Update countdown every second
                int[] remaining = {9};

                emergencyCountdownTask =
                        scheduler.scheduleAtFixedRate(() -> {

                            if (!running || !emergencyActive) {
                                return;
                            }

                            if (countdownListener != null) {
                                countdownListener.accept(remaining[0]);
                            }

                            remaining[0]--;

                        }, 1, 1, TimeUnit.SECONDS);

            }, 1, TimeUnit.SECONDS);

            // Step 4: End emergency GREEN after 10 seconds
            scheduler.schedule(() -> {

                if (!running || !emergencyActive) {
                    return;
                }

                // Cancel emergency countdown
                if (emergencyCountdownTask != null) {
                    emergencyCountdownTask.cancel(false);
                    emergencyCountdownTask = null;
                }

                setAllRed();

                if (countdownListener != null) {
                    countdownListener.accept(0);
                }

                System.out.println(
                        "Emergency priority completed. All signals RED."
                );

                // Step 5: Wait 1 second, then resume normal simulation
                scheduler.schedule(() -> {

                    if (!running) {
                        return;
                    }

                    emergencyActive = false;
                    emergencyRequestPending = false;
                    lastPhase = -1;

                    if (emergencyStatusListener != null) {
                        emergencyStatusListener.accept(false);
                    }

                    System.out.println(
                            "Normal traffic simulation resumed!"
                    );

                }, 1, TimeUnit.SECONDS);

            }, 11, TimeUnit.SECONDS);

        });
        return true;
    }

    // Set all signals RED
    private void setAllRed() {

        updateSignal("North", TrafficLightState.RED);
        updateSignal("South", TrafficLightState.RED);
        updateSignal("East", TrafficLightState.RED);
        updateSignal("West", TrafficLightState.RED);
    }

    // Normal traffic signal phases
    private void changeTrafficSignals(int phase) {

        // Phase 1: North-South GREEN
        if (phase < 10) {

            updateSignal("East", TrafficLightState.RED);
            updateSignal("West", TrafficLightState.RED);

            updateSignal("North", TrafficLightState.GREEN);
            updateSignal("South", TrafficLightState.GREEN);

        }

        // Phase 2: North-South YELLOW
        else if (phase < 13) {

            updateSignal("North", TrafficLightState.YELLOW);
            updateSignal("South", TrafficLightState.YELLOW);

            updateSignal("East", TrafficLightState.RED);
            updateSignal("West", TrafficLightState.RED);

        }

        // Phase 3: East-West GREEN
        else if (phase < 23) {

            updateSignal("North", TrafficLightState.RED);
            updateSignal("South", TrafficLightState.RED);

            updateSignal("East", TrafficLightState.GREEN);
            updateSignal("West", TrafficLightState.GREEN);

        }

        // Phase 4: East-West YELLOW
        else {

            updateSignal("East", TrafficLightState.YELLOW);
            updateSignal("West", TrafficLightState.YELLOW);

            updateSignal("North", TrafficLightState.RED);
            updateSignal("South", TrafficLightState.RED);

        }
    }


    // Update signal and notify JavaFX dashboard

    private void updateSignal(
            String roadName,
            TrafficLightState state) {

        controller.changeSignal(roadName, state);

        // Save signal change in MySQL
        trafficLogDAO.saveTrafficLog(
                roadName,
                state.toString()
        );

        // Update JavaFX dashboard
        if (signalListener != null) {
            signalListener.accept(roadName, state);
        }
    }


    // Stop simulation
    public void stopSimulation() {

        if (!running) {
            return;
        }

        // Cancel emergency countdown
        if (emergencyCountdownTask != null) {
            emergencyCountdownTask.cancel(false);
            emergencyCountdownTask = null;
        }

        // Stop scheduler
        scheduler.shutdownNow();

        running = false;
        emergencyActive = false;
        emergencyRequestPending = false;

        // Turn all traffic signals RED
        setAllRed();

        // Reset countdown
        if (countdownListener != null) {
            countdownListener.accept(0);
        }

        // Notify dashboard that emergency is no longer active
        if (emergencyStatusListener != null) {
            emergencyStatusListener.accept(false);
        }

        System.out.println("Traffic simulation stopped!");
    }
}
