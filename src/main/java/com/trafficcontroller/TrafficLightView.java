
package com.trafficcontroller;

import com.trafficcontroller.model.TrafficLightState;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

public class TrafficLightView extends VBox {

    private Circle redLight;
    private Circle yellowLight;
    private Circle greenLight;

    private Label roadLabel;

    public TrafficLightView(String roadName) {

        roadLabel = new Label(roadName);

        redLight = new Circle(16);
        yellowLight = new Circle(16);
        greenLight = new Circle(16);

        VBox lights = new VBox(12);
        lights.setAlignment(Pos.CENTER);
        lights.setStyle(
                "-fx-background-color: #222222;" +
                        "-fx-padding: 15;" +
                        "-fx-background-radius: 15;"
        );
        lights.getChildren().addAll(redLight, yellowLight, greenLight);

        setSpacing(10);
        setAlignment(Pos.CENTER);

        getChildren().addAll(roadLabel, lights);

        setSignal(TrafficLightState.RED);
    }

    public void setSignal(TrafficLightState state) {

        redLight.setFill(
                state == TrafficLightState.RED
                        ? javafx.scene.paint.Color.RED
                        : javafx.scene.paint.Color.DARKRED
        );

        yellowLight.setFill(
                state == TrafficLightState.YELLOW
                        ? javafx.scene.paint.Color.YELLOW
                        : javafx.scene.paint.Color.DARKGOLDENROD
        );

        greenLight.setFill(
                state == TrafficLightState.GREEN
                        ? javafx.scene.paint.Color.LIMEGREEN
                        : javafx.scene.paint.Color.DARKGREEN
        );
    }
}
