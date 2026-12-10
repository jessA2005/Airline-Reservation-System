package com.airline.ui.passenger;

import com.airline.ui.LoginView;
import com.airline.user.Passenger;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class PassengerView {

    private final Passenger passenger;

    public PassengerView(Passenger passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger is required.");
        }
        this.passenger = passenger;
    }

    public Scene getScene(Stage primarystage) {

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

        SearchFlightsView searchFlightsView = new SearchFlightsView(passenger, () -> btnBookings.fire());
        ProfileView profileView = new ProfileView(passenger);
        MyBookingsView myBookingsView = new MyBookingsView(passenger, () -> btnSearch.fire());

        layout.setLeft(sidePanel);
        layout.setCenter(searchFlightsView.getView());

        btnSignout.setOnAction(e -> {
            if (passenger.isLoggedIn()) {
                passenger.logout();
            }
            LoginView loginView = new LoginView();
            primarystage.setScene(loginView.getScene(primarystage));
        });

        btnSearch.setOnAction(e -> {
            btnSearch.getStyleClass().remove("active");
            btnBookings.getStyleClass().remove("active");
            btnProfile.getStyleClass().remove("active");
            btnSearch.getStyleClass().add("active");
            layout.setCenter(searchFlightsView.getView()); 
        });

        btnBookings.setOnAction(e -> {
            btnSearch.getStyleClass().remove("active");
            btnBookings.getStyleClass().remove("active");
            btnProfile.getStyleClass().remove("active");
            btnBookings.getStyleClass().add("active");
            layout.setCenter(myBookingsView.getView());
        });

        btnProfile.setOnAction(e -> {
            btnSearch.getStyleClass().remove("active");
            btnBookings.getStyleClass().remove("active");
            btnProfile.getStyleClass().remove("active");
            btnProfile.getStyleClass().add("active");
            layout.setCenter(profileView.getView());
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidePanel.getChildren().addAll(menuLabel, btnSearch, btnBookings, btnProfile, spacer, btnSignout);

        Scene passengerScene = new Scene(layout, 1200, 700);
        passengerScene.getStylesheets().add(getClass().getResource("../css/style.css").toExternalForm());

        return passengerScene;
    }
}
