
package com.trafficcontroller;

import com.trafficcontroller.controller.TrafficController;
import com.trafficcontroller.model.TrafficLightState;
import com.trafficcontroller.model.EmergencyVehicle;
import com.trafficcontroller.model.EmergencyVehicleType;
import com.trafficcontroller.model.TrafficLog;
import com.trafficcontroller.service.TrafficSimulationService;
import com.trafficcontroller.dao.TrafficLogDAO;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

import com.trafficcontroller.model.EmergencyLog;
import com.trafficcontroller.dao.EmergencyLogDAO;
public class MainApp extends Application {

    private TrafficSimulationService simulation;

    private Map<String, TrafficLightView> trafficLights =
            new HashMap<>();

    private int nextVehicleId = 101;
    @Override
    public void start(Stage stage) {
        Label heading = new Label("TRAFFIC CONTROLLER SYSTEM");

        heading.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1E293B;"
        );

        heading.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;"
        );

        Label statusLabel = new Label("Status: STOPPED");
        statusLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label countdownLabel = new Label("Time remaining: --");
        countdownLabel.setStyle("-fx-font-size: 20px;");

        // Create traffic lights
        TrafficLightView northLight = new TrafficLightView("NORTH");
        TrafficLightView southLight = new TrafficLightView("SOUTH");
        TrafficLightView eastLight = new TrafficLightView("EAST");
        TrafficLightView westLight = new TrafficLightView("WEST");

        trafficLights.put("North", northLight);
        trafficLights.put("South", southLight);
        trafficLights.put("East", eastLight);
        trafficLights.put("West", westLight);

        // Arrange traffic lights
        GridPane signalGrid = new GridPane();

        signalGrid.setAlignment(Pos.CENTER);
        signalGrid.setHgap(80);
        signalGrid.setVgap(50);

        signalGrid.add(northLight, 1, 0);
        signalGrid.add(westLight, 0, 1);
        signalGrid.add(eastLight, 2, 1);
        signalGrid.add(southLight, 1, 2);

        // Create controller and simulation
        TrafficController controller = new TrafficController();
        simulation = new TrafficSimulationService(controller);

        // Connect signal updates
        simulation.setSignalListener((roadName, state) -> {

            Platform.runLater(() -> {

                TrafficLightView light = trafficLights.get(roadName);

                if (light != null) {
                    light.setSignal(state);
                }

            });

        });

        // Connect countdown updates
        simulation.setCountdownListener(seconds -> {

            Platform.runLater(() -> {

                countdownLabel.setText(
                        "Time remaining: " + seconds + " seconds"
                );

            });

        });

        // Start and Stop buttons
        Button startButton = new Button("Start Simulation");
        Button stopButton = new Button("Stop Simulation");

        startButton.setPrefSize(180, 40);
        stopButton.setPrefSize(180, 40);

        stopButton.setDisable(true);

        startButton.setStyle(
                "-fx-background-color: #16A34A;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;"
        );

        stopButton.setStyle(
                "-fx-background-color: #DC2626;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;"
        );

        // Emergency vehicle selection
        Label emergencyHeading =
                new Label("EMERGENCY VEHICLE PRIORITY");

        emergencyHeading.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #B91C1C;"
        );

        ComboBox<EmergencyVehicleType> vehicleChoice =
                new ComboBox<>();

        vehicleChoice.getItems().addAll(
                EmergencyVehicleType.values()
        );

        vehicleChoice.setPromptText("Select vehicle type");

        ComboBox<String> roadChoice = new ComboBox<>();

        roadChoice.getItems().addAll(
                "North", "South", "East", "West"
        );

        roadChoice.setPromptText("Select road");

        Button emergencyButton =
                new Button("Request Emergency Priority");

        emergencyButton.setPrefSize(240, 40);

        emergencyButton.setStyle(
                "-fx-background-color: #B91C1C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;"
        );

        Label emergencyStatus =
                new Label("No emergency request");

        simulation.setEmergencyStatusListener(active -> {
            Platform.runLater(() -> {
                emergencyButton.setDisable(active);

                if (!active) {
                    emergencyStatus.setText(
                            "Emergency completed. Normal traffic resumed."
                    );
                }
            });
        });
        emergencyButton.setPrefSize(240, 40);

        // Initially disable emergency controls
        vehicleChoice.setDisable(true);
        roadChoice.setDisable(true);
        emergencyButton.setDisable(true);

        // Start simulation action
        startButton.setOnAction(event -> {

            simulation.startSimulation();

            statusLabel.setText("Status: RUNNING");

            startButton.setDisable(true);
            stopButton.setDisable(false);

            vehicleChoice.setDisable(false);
            roadChoice.setDisable(false);
            emergencyButton.setDisable(false);

        });

        // Stop simulation action
        stopButton.setOnAction(event -> {

            simulation.stopSimulation();

            statusLabel.setText("Status: STOPPED");
            countdownLabel.setText("Time remaining: --");

            startButton.setDisable(false);
            stopButton.setDisable(true);

            vehicleChoice.setDisable(true);
            roadChoice.setDisable(true);
            emergencyButton.setDisable(true);

            emergencyStatus.setText("No emergency request");

        });

        // Emergency request action
        emergencyButton.setOnAction(event -> {

            EmergencyVehicleType type = vehicleChoice.getValue();

            String road = roadChoice.getValue();

            if (type == null || road == null) {

                emergencyStatus.setText(
                        "Please select vehicle type and road!"
                );

                return;
            }

            EmergencyVehicle vehicle =
                    new EmergencyVehicle(
                            nextVehicleId++,
                            type,
                            road
                    );

            boolean accepted =
                    simulation.requestEmergencyPriority(vehicle);

            if (accepted) {
                emergencyStatus.setText(
                        type + " request submitted for " + road
                );
                emergencyButton.setDisable(true);
            } else {
                emergencyStatus.setText(
                        "Emergency already in progress or simulation stopped!"
                );
            }
        });

        // Emergency panel
        VBox emergencyPanel = new VBox(
                10,
                emergencyHeading,
                vehicleChoice,
                roadChoice,
                emergencyButton,
                emergencyStatus
        );

        emergencyPanel.setAlignment(Pos.CENTER);
        emergencyPanel.setPadding(new Insets(15));

        emergencyPanel.setStyle(
                "-fx-background-color: #E2E8F0;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 12;"
        );
        // Traffic history button
        Button historyButton =
                new Button("View Traffic History");

        historyButton.setPrefSize(220, 40);

        historyButton.setStyle(
                "-fx-background-color: #2563EB;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;"
        );

        // Traffic history button action
        historyButton.setOnAction(event -> {

            TrafficLogDAO dao = new TrafficLogDAO();

            // Retrieve records from MySQL
            ObservableList<TrafficLog> logs =
                    FXCollections.observableArrayList(
                            dao.getAllTrafficLogs()
                    );

            // Create history table
            TableView<TrafficLog> table = new TableView<>();

            TableColumn<TrafficLog, Integer> idColumn =
                    new TableColumn<>("Log ID");

            idColumn.setCellValueFactory(
                    new PropertyValueFactory<>("logId")
            );

            TableColumn<TrafficLog, String> roadColumn =
                    new TableColumn<>("Road");

            roadColumn.setCellValueFactory(
                    new PropertyValueFactory<>("roadName")
            );

            TableColumn<TrafficLog, String> signalColumn =
                    new TableColumn<>("Signal");

            signalColumn.setCellValueFactory(
                    new PropertyValueFactory<>("signalState")
            );

            TableColumn<TrafficLog, java.time.LocalDateTime> timeColumn =
                    new TableColumn<>("Changed At");

            timeColumn.setCellValueFactory(
                    new PropertyValueFactory<>("changedAt")
            );

            table.getColumns().addAll(
                    idColumn,
                    roadColumn,
                    signalColumn,
                    timeColumn
            );

            table.setItems(logs);
            table.setColumnResizePolicy(
                    TableView.CONSTRAINED_RESIZE_POLICY
            );

            // Create separate history window
            Label historyHeading =
                    new Label("TRAFFIC SIGNAL HISTORY");

            historyHeading.setStyle(
                    "-fx-font-size: 20px; -fx-font-weight: bold;"
            );

            VBox historyLayout = new VBox(
                    15,
                    historyHeading,
                    table
            );

            historyLayout.setPadding(new Insets(20));

            Stage historyStage = new Stage();

            historyStage.setTitle("Traffic History");
            historyStage.initOwner(stage);

            historyStage.setScene(
                    new Scene(historyLayout, 750, 500)
            );

            historyStage.show();

        });


// Emergency history button
        Button emergencyHistoryButton =
                new Button("View Emergency History");

        emergencyHistoryButton.setPrefSize(220, 40);

        emergencyHistoryButton.setStyle(
                "-fx-background-color: #475569;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;"
        );

// Emergency history button action
        emergencyHistoryButton.setOnAction(event -> {

            EmergencyLogDAO dao = new EmergencyLogDAO();

            ObservableList<EmergencyLog> logs =
                    FXCollections.observableArrayList(
                            dao.getAllEmergencyLogs()
                    );

            TableView<EmergencyLog> table = new TableView<>();

            TableColumn<EmergencyLog, Integer> idColumn =
                    new TableColumn<>("Emergency ID");
            idColumn.setCellValueFactory(
                    new PropertyValueFactory<>("emergencyId")
            );

            TableColumn<EmergencyLog, Integer> vehicleIdColumn =
                    new TableColumn<>("Vehicle ID");
            vehicleIdColumn.setCellValueFactory(
                    new PropertyValueFactory<>("vehicleId")
            );

            TableColumn<EmergencyLog, String> typeColumn =
                    new TableColumn<>("Vehicle Type");
            typeColumn.setCellValueFactory(
                    new PropertyValueFactory<>("vehicleType")
            );

            TableColumn<EmergencyLog, String> roadColumn =
                    new TableColumn<>("Road");
            roadColumn.setCellValueFactory(
                    new PropertyValueFactory<>("roadName")
            );

            TableColumn<EmergencyLog, java.time.LocalDateTime> timeColumn =
                    new TableColumn<>("Requested At");
            timeColumn.setCellValueFactory(
                    new PropertyValueFactory<>("requestedAt")
            );

            table.getColumns().addAll(
                    idColumn,
                    vehicleIdColumn,
                    typeColumn,
                    roadColumn,
                    timeColumn
            );

            table.setItems(logs);
            table.setColumnResizePolicy(
                    TableView.CONSTRAINED_RESIZE_POLICY
            );

            Label historyHeading =
                    new Label("EMERGENCY VEHICLE HISTORY");

            historyHeading.setStyle(
                    "-fx-font-size: 20px; -fx-font-weight: bold;"
            );

            VBox historyLayout = new VBox(
                    15,
                    historyHeading,
                    table
            );

            historyLayout.setPadding(new Insets(20));

            Stage historyStage = new Stage();
            historyStage.setTitle("Emergency History");
            historyStage.initOwner(stage);

            historyStage.setScene(
                    new Scene(historyLayout, 850, 500)
            );

            historyStage.show();
        });


        // Main center layout
        VBox centerLayout = new VBox(
                10,
                heading,
                statusLabel,
                countdownLabel,
                signalGrid,
                emergencyPanel,
                historyButton,
                emergencyHistoryButton
        );

        centerLayout.setAlignment(Pos.CENTER);
        centerLayout.setPadding(new Insets(10));

        centerLayout.setStyle(
                "-fx-background-color: #F2F4F7;"
        );

        // Start and Stop button layout
        VBox buttons = new VBox(
                15,
                startButton,
                stopButton
        );

        buttons.setAlignment(Pos.CENTER);

        // Main layout
        BorderPane root = new BorderPane();

        ScrollPane scrollPane = new ScrollPane(centerLayout);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        root.setCenter(scrollPane);
        root.setBottom(buttons);

        BorderPane.setAlignment(buttons, Pos.CENTER);

        BorderPane.setMargin(
                buttons,
                new Insets(10, 10, 20, 10)
        );

        Scene scene = new Scene(root, 900, 750);

        stage.setTitle("Traffic Controller System");
        stage.setScene(scene);

        stage.setOnCloseRequest(event -> {
            if (simulation != null) {
                simulation.stopSimulation();
            }

        });

        stage.show();
    }

    @Override
    public void stop() {

        if (simulation != null) {
            simulation.stopSimulation();
        }

    }
    public static void main(String[] args) {
        launch(args);
    }
}
