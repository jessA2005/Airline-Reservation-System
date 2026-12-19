package com.airline.ui.controller;

import com.airline.booking.Booking;
import com.airline.booking.BookingStatus;
import com.airline.system.AirlineSystem;
import com.airline.ticket.Ticket;
import com.airline.ui.passenger.PaymentView;
import com.airline.ui.passenger.TicketView;
import com.airline.user.Passenger;
import java.util.List;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class MyBookingsController {

    private final Passenger passenger;
    private final AirlineSystem system;
    private final PassengerController passengerController;

    public MyBookingsController(Passenger passenger, AirlineSystem system, PassengerController passengerController) {
        if (system == null) {
            throw new IllegalArgumentException("AirlineSystem is required.");
        }
        this.passenger = passenger;
        this.system = system;
        this.passengerController = passengerController;
    }

    public List<Booking> getPassengerBookings() {
        return system.getBookingManager().getBookingsForPassenger(passenger);
    }

    public long countActiveBookings(List<Booking> bookings) {
        return bookings.stream()
                .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
                .count();
    }

    public long countCancelledBookings(List<Booking> bookings) {
        return bookings.stream()
                .filter(booking -> booking.getStatus() == BookingStatus.CANCELLED)
                .count();
    }

    public double calculateTotalSpent(List<Booking> bookings) {
        return bookings.stream()
                .filter(booking -> booking.getStatus() == BookingStatus.CONFIRMED)
                .mapToDouble(Booking::getTotalAmount)
                .sum();
    }

    public void onBookFlightClicked() {
        passengerController.showSearchFlights();
    }

    public boolean payBooking(Booking booking) {
        return new PaymentView(booking, system).showAndWait();
    }

    public void showTicket(Booking booking) {
        Ticket ticket = system.getTicket(booking);
        if (ticket == null) {
            showMessage(Alert.AlertType.INFORMATION, "Ticket unavailable",
                    "No ticket is available for this booking.");
            return;
        }
        new TicketView(booking, ticket).showAndWait();
    }

    public boolean cancelBooking(Booking booking) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel booking " + booking.getBookingId() + "? Any refund depends on the payment method.",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.setTitle("Cancel booking");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return false;
        }
        try {
            boolean refunded = system.cancelBooking(passenger, booking.getBookingId());
            showMessage(Alert.AlertType.INFORMATION, "Booking cancelled",
                    refunded ? "The booking was cancelled and the demo refund succeeded."
                            : "The booking was cancelled. No refund was issued.");
            return true;
        } catch (Exception exception) {
            showMessage(Alert.AlertType.ERROR, "Could not cancel booking", exception.getMessage());
            return false;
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
