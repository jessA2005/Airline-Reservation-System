package com.airline.ui.controller;

import com.airline.ui.*;
import com.airline.ui.util.Admin.AdminOverview;
import com.airline.flight.Flight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private static final List<Flight> flights = new ArrayList<>();
    private final Stage stage;

    public AdminController(Stage stage) {
        this.stage = stage;
    }

    public static List<Flight> getFlights() {
        return flights;
    }

    public void goTo(String page) {
        switch (page) {
            case "Overview": stage.setContentView(new AdminOverview().getContentView()); break;
            case "Flights":  stage.setContentView(new AdminFlights().getContentView()); break;
            case "Airlines": stage.setContentView(new AdminAirlines().getContentView()); break;
            case "Airports": stage.setContentView(new AdminAirports().getContentView()); break;
            case "Users":    stage.setContentView(new AdminUsers().getContentView()); break;
            case "Bookings": stage.setContentView(new AdminBookings().getContentView()); break;
            case "Payments": stage.setContentView(new AdminPayments().getContentView()); break;
        }
    }

    public void logout() {
        stage.setScene(new LoginView().getScene(stage));
    }
}
