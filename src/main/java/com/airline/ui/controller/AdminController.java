package com.airline.ui.controller;

import com.airline.booking.BookingManager;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.exception.InvalidBookingException;
import com.airline.flight.AirlineManager;
import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.flight.FlightManager;
import com.airline.flight.FlightStatus;
import com.airline.payment.PaymentManager;
import com.airline.system.AirlineSystem;
import com.airline.ui.navigation.SceneNavigator;
import com.airline.ui.util.Admin.AdminAirlines;
import com.airline.ui.util.Admin.AdminAirports;
import com.airline.ui.util.Admin.AdminBookings;
import com.airline.ui.util.Admin.AdminFlights;
import com.airline.ui.util.Admin.AdminOverview;
import com.airline.ui.util.Admin.AdminPayments;
import com.airline.ui.util.Admin.AdminUsers;
import com.airline.user.Admin;
import com.airline.user.UserManager;
import javafx.scene.layout.Pane;
import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private static final AirlineSystem system = AirlineSystem.getInstance();
    private static final List<Airport> airports = new ArrayList<>();

    private final Admin admin;
    private final SceneNavigator navigator;
    private final Pane contentArea;


    public AdminController(SceneNavigator navigator, Pane contentArea, Admin admin) {
        if (navigator == null || contentArea == null || admin == null) {
            throw new IllegalArgumentException("Navigator, content area, and authenticated admin are required.");
        }
        this.navigator = navigator;
        this.contentArea = contentArea;
        this.admin = admin;
    }

    public static FlightManager getFlightManager() {
        return system.getFlightManager();
    }

    public static void addFlight(Flight flight) {
        system.addFlight(flight);
    }

    public static void cancelFlight(String flightId)
            throws BookNotFoundException, InvalidBookingException {
        system.cancelFlight(flightId);
    }

    public static AirlineManager getAirlineManager() {
        return system.getAirlineManager();
    }

    public static UserManager getUserManager() {
        return system.getUserManager();
    }

    public static BookingManager getBookingManager() {
        return system.getBookingManager();
    }

    public static PaymentManager getPaymentManager() {
        return system.getPaymentManager();
    }

    public static List<Airport> getAirports() {
        for (Flight flight : system.getFlightManager().getAllFlights()) {
            if (flight.getStatus() == FlightStatus.CANCELLED) {
                continue;
            }
            addAirportIfMissing(flight.getOrigin());
            addAirportIfMissing(flight.getDestination());
        }
        return airports;
    }

    public static int removeAirport(Airport airport)
            throws BookNotFoundException, InvalidBookingException {
        if (airport == null) {
            throw new IllegalArgumentException("Airport cannot be null.");
        }
        int cancelledFlights = system.cancelFlightsUsingAirport(airport);
        airports.removeIf(existing -> existing.getAirportCode().equalsIgnoreCase(airport.getAirportCode()));
        return cancelledFlights;
    }

    private static void addAirportIfMissing(Airport candidate) {
        boolean alreadyPresent = airports.stream()
                .anyMatch(airport -> airport.getAirportCode().equalsIgnoreCase(candidate.getAirportCode()));
        if (!alreadyPresent) {
            airports.add(candidate);
        }
    }

    public void goTo(String page) {
        switch (page) {
            case "Overview":
                contentArea.getChildren().setAll(new AdminOverview().getContentView());
                break;
            case "Flights":
                contentArea.getChildren().setAll(new AdminFlights().getContentView());
                break;
            case "Airlines":
                contentArea.getChildren().setAll(new AdminAirlines().getContentView());
                break;
            case "Airports":
                contentArea.getChildren().setAll(new AdminAirports().getContentView());
                break;
            case "Users":
                contentArea.getChildren().setAll(new AdminUsers().getContentView());
                break;
            case "Bookings":
                contentArea.getChildren().setAll(new AdminBookings().getContentView());
                break;
            case "Payments":
                contentArea.getChildren().setAll(new AdminPayments().getContentView());
                break;
            default:
                throw new IllegalArgumentException("Unknown admin page: " + page);
        }
    }

    public void logout() {
        if (admin.isLoggedIn()) {

            admin.logout();
        }
        navigator.showLogin();
    }
}
