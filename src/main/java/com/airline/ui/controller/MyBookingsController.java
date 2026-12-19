package com.airline.ui.controller;

import com.airline.booking.Booking;
import com.airline.booking.BookingStatus;
import com.airline.payment.CreditCardPayment;
import com.airline.payment.DigitalWalletPayment;
import com.airline.payment.PaymentMethod;
import com.airline.system.AirlineSystem;
import com.airline.ticket.Ticket;
import com.airline.user.Passenger;
import java.util.List;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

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
        PaymentMethod method = requestPaymentMethod();
        if (method == null) {
            return false;
        }
        try {
            Ticket ticket = system.payAndConfirm(booking.getBookingId(), method);
            showMessage(Alert.AlertType.INFORMATION, "Payment successful",
                    "Your booking is confirmed. Ticket: " + ticket.getTicketId());
            return true;
        } catch (Exception exception) {
            showMessage(Alert.AlertType.ERROR, "Payment failed", exception.getMessage());
            return false;
        }
    }

    public void showTicket(Booking booking) {
        Ticket ticket = system.getTicket(booking);
        if (ticket == null) {
            showMessage(Alert.AlertType.INFORMATION, "Ticket unavailable",
                    "No ticket is available for this booking.");
            return;
        }
        showMessage(Alert.AlertType.INFORMATION, "Ticket " + ticket.getTicketId(),
                "Flight: " + booking.getFlight().getFlightId()
                + "\nRoute: " + booking.getFlight().getOrigin().getCity() + " to "
                + booking.getFlight().getDestination().getCity()
                + "\nSeat: " + booking.getSeat()
                + "\nStatus: " + ticket.getStatus());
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

    private PaymentMethod requestPaymentMethod() {
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>("Credit card (demo)",
                "Credit card (demo)", "Digital wallet (demo)");
        typeDialog.setTitle("Demo payment");
        typeDialog.setHeaderText("Choose a simulated payment method");
        typeDialog.setContentText("Payment method:");
        String type = typeDialog.showAndWait().orElse(null);
        if (type == null) {
            return null;
        }
        if (type.startsWith("Credit")) {
            String cardholder = requestText("Cardholder name", "Enter cardholder name");
            if (cardholder == null) return null;
            String cardNumber = requestText("Card number", "Enter a demo card number (at least 16 digits)");
            if (cardNumber == null) return null;
            return new CreditCardPayment(cardNumber, cardholder);
        }
        String provider = requestText("Wallet provider", "Enter a wallet provider");
        if (provider == null) return null;
        String account = requestText("Wallet account", "Enter a demo wallet account");
        return account == null ? null : new DigitalWalletPayment(provider, account);
    }

    private String requestText(String title, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Demo payment");
        dialog.setHeaderText(title);
        dialog.setContentText(prompt + ":");
        return dialog.showAndWait().orElse(null);
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "The operation could not be completed." : message);
        alert.showAndWait();
    }
}
