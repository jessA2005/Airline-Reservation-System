package com.airline.ui.passenger;

import com.airline.system.AirlineSystem;
import com.airline.ui.controller.PassengerController;
import com.airline.ui.navigation.SceneNavigator;
import com.airline.user.Passenger;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class PassengerView {

    private final Passenger passenger;
    private final SceneNavigator navigator;
    private final AirlineSystem system;

    public PassengerView(Passenger passenger, SceneNavigator navigator, AirlineSystem system) {
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger is required.");
        }
        if (navigator == null) {
            throw new IllegalArgumentException("SceneNavigator is required.");
        }
        if (system == null) {
            throw new IllegalArgumentException("AirlineSystem is required.");
        }
        this.passenger = passenger;
        this.navigator = navigator;
        this.system = system;
    }

    public Scene getScene() {
        BorderPane layout = new BorderPane();

        VBox sidePanel = new VBox();
        sidePanel.getStyleClass().add("passenger-sidepanel");

        Label menuLabel = new Label("MENU");
        menuLabel.getStyleClass().add("menu-label");

        Button btnSearch = new Button("Search flights");
        btnSearch.getStyleClass().addAll("nav-button", "active");
        btnSearch.setMaxWidth(Double.MAX_VALUE);

        Button btnBookings = new Button("My bookings");
        btnBookings.getStyleClass().add("nav-button");
        btnBookings.setMaxWidth(Double.MAX_VALUE);

        Button btnProfile = new Button("Profile");
        btnProfile.getStyleClass().add("nav-button");
        btnProfile.setMaxWidth(Double.MAX_VALUE);

        Button btnSignout = new Button("Sign out");
        btnSignout.getStyleClass().add("signout-button");
        btnSignout.setMaxWidth(Double.MAX_VALUE);

        PassengerController controller = new PassengerController(
                passenger, navigator, system, layout, btnSearch, btnBookings, btnProfile);

        layout.setLeft(sidePanel);
        controller.showSearchFlights();

        btnSignout.setOnAction(e -> controller.onSignOutClicked());
        btnSearch.setOnAction(e -> controller.showSearchFlights());
        btnBookings.setOnAction(e -> controller.showMyBookings());
        btnProfile.setOnAction(e -> controller.showProfile());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidePanel.getChildren().addAll(menuLabel, btnSearch, btnBookings, btnProfile, spacer, btnSignout);

        Scene passengerScene = new Scene(layout, 1200, 700);
        passengerScene.getStylesheets().add(getClass().getResource("../css/style.css").toExternalForm());

        return passengerScene;
    }
}