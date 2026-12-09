package com.airline.ui.controller;

import com.airline.ui.*;
import com.airline.ui.util.Admin.AdminFlights;
import com.airline.ui.util.Admin.AdminOverview;
import com.airline.flight.Airport;
import com.airline.flight.Flight;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private static final List<Flight> flights = new ArrayList<>();
    private final Stage stage;
    private final Pane contentArea;
    private static final List<Airport> airports = new ArrayList<>();



    public AdminController(Stage stage, Pane contentArea) {
        this.stage = stage;
        this.contentArea = contentArea;
    }

    public static List<Flight> getFlights() {
        return flights;
    }

    public static List<Airport> getAirports() {
        return airports;
    }

    public void goTo(String page) {
        switch (page) {
            case "Overview": contentArea.getChildren().setAll(new AdminOverview().getContentView()); break;
            case "Flights":  contentArea.getChildren().setAll(new AdminFlights().getContentView()); break;
            case "Airlines": contentArea.getChildren().setAll(new AdminAirlines().getContentView()); break;
            case "Airports": contentArea.getChildren().setAll(new AdminAirports().getContentView()); break;
            case "Users":    contentArea.getChildren().setAll(new AdminUsers().getContentView()); break;
            case "Bookings": contentArea.getChildren().setAll(new AdminBookings().getContentView()); break;
            case "Payments": contentArea.getChildren().setAll(new AdminPayments().getContentView()); break;
        }
    }

    public void logout() {
        stage.setScene(new LoginView().getScene(stage));
    }
}
