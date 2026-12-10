package com.airline.ui.passenger;

import com.airline.booking.Booking;
import com.airline.booking.BookingStatus;
import com.airline.payment.CreditCardPayment;
import com.airline.payment.DigitalWalletPayment;
import com.airline.payment.PaymentMethod;
import com.airline.system.AirlineSystem;
import com.airline.ticket.Ticket;
import com.airline.user.Passenger;
import java.util.List;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MyBookingsView {
    private final Passenger passenger;
    private final Runnable onBookFlight;
    private final AirlineSystem system = AirlineSystem.getInstance();
    private final VBox bookingsList = new VBox(12);
    private final Label activeValue = new Label();
    private final Label cancelledValue = new Label();
    private final Label spentValue = new Label();
    private final Label countLabel = new Label();

    public MyBookingsView(Passenger passenger, Runnable onBookFlight) {
        this.passenger = passenger;
        this.onBookFlight = onBookFlight;
    }

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox headerText = new VBox(4);
        Label titleLabel = new Label("My bookings");
        titleLabel.getStyleClass().add("hello-title");
        Label subtitleLabel = new Label("View tickets, pay for pending bookings, or cancel a trip.");
        subtitleLabel.getStyleClass().add("page-subtitle");
        headerText.getChildren().addAll(titleLabel, subtitleLabel);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        Button bookFlightButton = new Button("Book a flight");
        bookFlightButton.getStyleClass().add("btn-primary");
        bookFlightButton.setOnAction(event -> onBookFlight.run());
        headerRow.getChildren().addAll(headerText, headerSpacer, bookFlightButton);

        HBox statsRow = new HBox(16);
        statsRow.getChildren().addAll(
                createStatCard("ACTIVE BOOKINGS", activeValue),
                createStatCard("CANCELLED", cancelledValue),
                createStatCard("TOTAL SPENT", spentValue));

        HBox listHeader = new HBox();
        listHeader.setAlignment(Pos.CENTER_LEFT);
        Label tripsLabel = new Label("Your trips");
        tripsLabel.getStyleClass().add("section-title");
        Region listSpacer = new Region();
        HBox.setHgrow(listSpacer, Priority.ALWAYS);
        countLabel.getStyleClass().add("section-count");
        listHeader.getChildren().addAll(tripsLabel, listSpacer, countLabel);

        bookingsList.setPadding(new Insets(4, 4, 12, 4));
        ScrollPane scrollPane = new ScrollPane(bookingsList);
        scrollPane.getStyleClass().add("flight-scroll");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        contentPanel.getChildren().addAll(headerRow, statsRow, listHeader, scrollPane);
        refreshBookings();
        return contentPanel;
    }

    private VBox createStatCard(String title, Label value) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(180);
        HBox.setHgrow(card, Priority.ALWAYS);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-label");
        value.getStyleClass().add("stat-value");
        card.getChildren().addAll(titleLabel, value);
        return card;
    }

    private void refreshBookings() {
        List<Booking> bookings = system.getBookingManager().getBookingsForPassenger(passenger);
        long activeCount = bookings.stream().filter(booking -> booking.getStatus() != BookingStatus.CANCELLED).count();
        long cancelledCount = bookings.stream().filter(booking -> booking.getStatus() == BookingStatus.CANCELLED).count();
        double totalSpent = bookings.stream().filter(booking -> booking.getStatus() == BookingStatus.CONFIRMED)
                .mapToDouble(Booking::getTotalAmount).sum();
        activeValue.setText(Long.toString(activeCount));
        cancelledValue.setText(Long.toString(cancelledCount));
        spentValue.setText(String.format(Locale.US, "$%.2f", totalSpent));
        countLabel.setText(bookings.size() + (bookings.size() == 1 ? " booking" : " bookings"));
        bookingsList.getChildren().clear();
        if (bookings.isEmpty()) {
            Label empty = new Label("You don’t have any bookings yet.");
            empty.getStyleClass().add("page-subtitle");
            bookingsList.getChildren().add(empty);
            return;
        }
        bookings.forEach(booking -> bookingsList.getChildren().add(createBookingCard(booking)));
    }

    private HBox createBookingCard(Booking booking) {
        HBox card = new HBox(16);
        card.getStyleClass().add("flight-card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox bookingBox = new VBox(2);
        bookingBox.setPrefWidth(105);
        Label bookingId = new Label("BK-" + booking.getBookingId().substring(0, 8));
        bookingId.getStyleClass().add("flight-main-text");
        Label flightId = new Label(booking.getFlight().getFlightId());
        flightId.getStyleClass().add("flight-sub-text");
        bookingBox.getChildren().addAll(bookingId, flightId);

        VBox routeBox = new VBox(2);
        routeBox.setPrefWidth(155);
        Label route = new Label(booking.getFlight().getOrigin().getAirportCode() + " → "
                + booking.getFlight().getDestination().getAirportCode());
        route.getStyleClass().add("flight-main-text");
        Label seat = new Label(booking.getSeat().getSeatNumber() + " · " + booking.getSeatClass());
        seat.getStyleClass().add("flight-sub-text");
        routeBox.getChildren().addAll(route, seat);

        Label departure = new Label(booking.getFlight().getDepartureTime() == null
                ? "Schedule unavailable"
                : booking.getFlight().getDepartureTime().format(
                        java.time.format.DateTimeFormatter.ofPattern("EEE d MMM, HH:mm")));
        departure.getStyleClass().add("flight-meta");
        departure.setPrefWidth(150);

        Label status = new Label(booking.getStatus().toString());
        status.getStyleClass().add(booking.getStatus() == BookingStatus.CANCELLED
                ? "badge-cancelled" : "badge-confirmed");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label total = new Label(String.format(Locale.US, "$%.2f", booking.getTotalAmount()));
        total.getStyleClass().add("flight-price");

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);
        if (booking.getStatus() == BookingStatus.PENDING) {
            Button payButton = new Button("Pay");
            payButton.getStyleClass().add("btn-select-seat");
            payButton.setOnAction(event -> payBooking(booking));
            actions.getChildren().add(payButton);
        } else if (booking.getStatus() == BookingStatus.CONFIRMED) {
            Button ticketButton = new Button("View ticket");
            ticketButton.getStyleClass().add("btn-select-seat");
            ticketButton.setOnAction(event -> showTicket(booking));
            actions.getChildren().add(ticketButton);
        }
        if (booking.getStatus() != BookingStatus.CANCELLED) {
            Button cancelButton = new Button("Cancel");
            cancelButton.getStyleClass().add("btn-cancel-booking");
            cancelButton.setOnAction(event -> cancelBooking(booking));
            actions.getChildren().add(cancelButton);
        }
        card.getChildren().addAll(bookingBox, routeBox, departure, status, spacer, total, actions);
        return card;
    }

    private void payBooking(Booking booking) {
        PaymentMethod method = requestPaymentMethod();
        if (method == null) {
            return;
        }
        try {
            Ticket ticket = system.payAndConfirm(booking.getBookingId(), method);
            showMessage(Alert.AlertType.INFORMATION, "Payment successful",
                    "Your booking is confirmed. Ticket: " + ticket.getTicketId());
            refreshBookings();
        } catch (Exception exception) {
            showMessage(Alert.AlertType.ERROR, "Payment failed", exception.getMessage());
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

    private void showTicket(Booking booking) {
        Ticket ticket = system.getTicket(booking);
        if (ticket == null) {
            showMessage(Alert.AlertType.INFORMATION, "Ticket unavailable", "No ticket is available for this booking.");
            return;
        }
        showMessage(Alert.AlertType.INFORMATION, "Ticket " + ticket.getTicketId(),
                "Flight: " + booking.getFlight().getFlightId()
                + "\nRoute: " + booking.getFlight().getOrigin().getCity() + " to "
                + booking.getFlight().getDestination().getCity()
                + "\nSeat: " + booking.getSeat()
                + "\nStatus: " + ticket.getStatus());
    }

    private void cancelBooking(Booking booking) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel booking " + booking.getBookingId() + "? Any refund depends on the payment method.",
                javafx.scene.control.ButtonType.CANCEL, ButtonType.OK);
        confirmation.setTitle("Cancel booking");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            boolean refunded = system.cancelBooking(passenger, booking.getBookingId());
            showMessage(Alert.AlertType.INFORMATION, "Booking cancelled",
                    refunded ? "The booking was cancelled and the demo refund succeeded."
                            : "The booking was cancelled. No refund was issued.");
            refreshBookings();
        } catch (Exception exception) {
            showMessage(Alert.AlertType.ERROR, "Could not cancel booking", exception.getMessage());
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
