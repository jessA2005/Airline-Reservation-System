package com.airline.ui.controller;

import com.airline.flight.Flight;
import com.airline.system.AirlineSystem;
import com.airline.ui.navigation.SceneNavigator;
import com.airline.ui.passenger.MyBookingsView;
import com.airline.ui.passenger.ProfileView;
import com.airline.ui.passenger.SearchFlightsView;
import com.airline.ui.passenger.SelectSeatView;
import com.airline.user.Passenger;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

public class PassengerController {

    private final Passenger passenger;
    private final SceneNavigator navigator;
    private final AirlineSystem system;
    private final BorderPane layout;
    private final Button btnSearch;
    private final Button btnBookings;
    private final Button btnProfile;

    public PassengerController(
            Passenger passenger,
            SceneNavigator navigator,
            AirlineSystem system,
            BorderPane layout,
            Button btnSearch,
            Button btnBookings,
            Button btnProfile) {
        this.passenger = passenger;
        this.navigator = navigator;
        this.system = system;
        this.layout = layout;
        this.btnSearch = btnSearch;
        this.btnBookings = btnBookings;
        this.btnProfile = btnProfile;
    }

    public void showSearchFlights() {
        setActiveButton(btnSearch);
        SearchFlightsView searchFlightsView = new SearchFlightsView(passenger, system, flight -> showSelectSeat(flight));
        layout.setCenter(searchFlightsView.getView());
    }

    public void showSelectSeat(Flight flight) {
        setActiveButton(btnSearch);
        SelectSeatView selectSeatView = new SelectSeatView(passenger, system, flight, this);
        layout.setCenter(selectSeatView.getView());
    }

    public void showMyBookings() {
        setActiveButton(btnBookings);
        MyBookingsView myBookingsView = new MyBookingsView(passenger, system, this);
        layout.setCenter(myBookingsView.getView());
    }

    public void showProfile() {
        setActiveButton(btnProfile);
        ProfileView profileView = new ProfileView(passenger);
        layout.setCenter(profileView.getView());
    }

    public void onSignOutClicked() {
        if (passenger.isLoggedIn()) {
            passenger.logout();
        }
        navigator.showLogin();
    }

    private void setActiveButton(Button activeButton) {
        btnSearch.getStyleClass().remove("active");
        btnBookings.getStyleClass().remove("active");
        btnProfile.getStyleClass().remove("active");
        activeButton.getStyleClass().add("active");
    }
}
