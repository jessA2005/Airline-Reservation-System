package com.airline.ui.passenger;

import com.airline.ui.LoginView;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PassengerView extends Application {

    @Override
    public void start(Stage primarystage) {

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

        SearchFlightsView searchFlightsView = new SearchFlightsView();
        ProfileView profileView = new ProfileView();
        MyBookingsView myBookingsView = new MyBookingsView();

        layout.setLeft(sidePanel);
        layout.setCenter(searchFlightsView.getView());

        btnSignout.setOnAction(e -> {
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

        primarystage.setScene(passengerScene);
        primarystage.setMinWidth(1050);
        primarystage.setMinHeight(640);
        primarystage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}