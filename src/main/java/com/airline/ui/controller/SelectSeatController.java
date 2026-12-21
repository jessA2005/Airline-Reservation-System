package com.airline.ui.controller;

import com.airline.booking.Booking;
import com.airline.booking.Seat;
import com.airline.booking.SeatClass;
import com.airline.booking.exception.InvalidBookingException;
import com.airline.booking.exception.SeatUnavailableException;
import com.airline.booking.pricing.StandardPricingStrategy;
import com.airline.flight.Flight;
import com.airline.system.AirlineSystem;
import com.airline.user.Passenger;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Alert;

public class SelectSeatController {

    private final Passenger passenger;
    private final AirlineSystem system;
    private final Flight flight;
    private final PassengerController passengerController;
    private final StandardPricingStrategy standardPricing = new StandardPricingStrategy();

    public SelectSeatController(
            Passenger passenger,
            AirlineSystem system,
            Flight flight,
            PassengerController passengerController) {
        if (system == null) {
            throw new IllegalArgumentException("AirlineSystem is required.");
        }
        this.passenger = passenger;
        this.system = system;
        this.flight = flight;
        this.passengerController = passengerController;
    }

    public double getDiscountRate() {
        return system.getBookingManager().getDiscountRate(passenger);
    }

    public double calculateOriginalCabinPrice(SeatClass seatClass) {
        return standardPricing.calculate(flight, new Seat("PRICE-PREVIEW", seatClass), passenger);
    }

    public double calculateCabinPrice(SeatClass seatClass) {
        return system.getBookingManager().calculatePrice(flight, seatClass, passenger);
    }

    public List<Seat> getAvailableSeatsForCabin(SeatClass seatClass) {
        List<Seat> filtered = new ArrayList<>();
        for (Seat seat : system.getSeatManager().getAvailableSeats(flight)) {
            if (seat.getSeatClass() == seatClass) {
                filtered.add(seat);
            }
        }
        return filtered;
    }

    public void onBackClicked() {
        passengerController.showSearchFlights();
    }

    public void onConfirmBookingClicked(Seat selectedSeat) {
        if (selectedSeat == null) {
            showMessage(Alert.AlertType.INFORMATION, "No seat selected", "Please select a seat first.");
            return;
        }
        try {
            system.bookSeat(passenger, flight, selectedSeat.getSeatNumber());
            passengerController.showMyBookings();
        } catch (SeatUnavailableException | InvalidBookingException exception) {
            showMessage(Alert.AlertType.ERROR, "Booking failed", exception.getMessage());
        }
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "The operation could not be completed." : message);
        alert.showAndWait();
    }
}
