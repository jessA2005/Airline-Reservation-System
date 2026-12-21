package com.airline.ui.passenger;

import com.airline.booking.Booking;
import com.airline.booking.BookingStatus;
import com.airline.system.AirlineSystem;
import com.airline.ui.controller.MyBookingsController;
import com.airline.ui.controller.PassengerController;
import com.airline.user.Passenger;
import java.util.List;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MyBookingsView {
    private final MyBookingsController controller;
    private final VBox bookingsList = new VBox(12);
    private final Label activeValue = new Label();
    private final Label cancelledValue = new Label();
    private final Label spentValue = new Label();
    private final Label countLabel = new Label();

    public MyBookingsView(Passenger passenger, AirlineSystem system, PassengerController passengerController) {
        this.controller = new MyBookingsController(passenger, system, passengerController);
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
        bookFlightButton.setOnAction(event -> controller.onBookFlightClicked());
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
        List<Booking> bookings = controller.getPassengerBookings();
        long activeCount = controller.countActiveBookings(bookings);
        long cancelledCount = controller.countCancelledBookings(bookings);
        double totalSpent = controller.calculateTotalSpent(bookings);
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
        HBox card = new HBox(12);
        card.getStyleClass().add("flight-card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox bookingBox = new VBox(2);
        bookingBox.setPrefWidth(95);
        bookingBox.setMinWidth(95);
        Label bookingId = new Label("BK-" + booking.getBookingId().substring(0, 8));
        bookingId.getStyleClass().add("flight-main-text");
        Label flightId = new Label(booking.getFlight().getFlightId());
        flightId.getStyleClass().add("flight-sub-text");
        bookingBox.getChildren().addAll(bookingId, flightId);

        VBox routeBox = new VBox(2);
        routeBox.setPrefWidth(130);
        routeBox.setMinWidth(120);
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
        departure.setPrefWidth(125);
        departure.setMinWidth(115);

        Label status = new Label(booking.getStatus().toString());
        String badgeClass = switch (booking.getStatus()) {
            case CONFIRMED -> "badge-confirmed";
            case PENDING -> "badge-pending";
            case CANCELLED -> "badge-cancelled";
        };
        status.getStyleClass().add(badgeClass);
        status.setMinWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label total = new Label(String.format(Locale.US, "$%.2f", booking.getTotalAmount()));
        total.getStyleClass().add("flight-price");
        total.setMinWidth(Region.USE_PREF_SIZE);

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setMinWidth(Region.USE_PREF_SIZE);
        if (booking.getStatus() == BookingStatus.PENDING) {
            Button payButton = new Button("Pay");
            payButton.getStyleClass().add("btn-select-seat");
            payButton.setMinWidth(Region.USE_PREF_SIZE);
            payButton.setOnAction(event -> {
                if (controller.payBooking(booking)) {
                    refreshBookings();
                }
            });
            actions.getChildren().add(payButton);
        } else if (booking.getStatus() == BookingStatus.CONFIRMED) {
            Button ticketButton = new Button("View ticket");
            ticketButton.getStyleClass().add("btn-select-seat");
            ticketButton.setMinWidth(Region.USE_PREF_SIZE);
            ticketButton.setOnAction(event -> controller.showTicket(booking));
            actions.getChildren().add(ticketButton);
        }
        if (booking.getStatus() != BookingStatus.CANCELLED) {
            Button cancelButton = new Button("Cancel");
            cancelButton.getStyleClass().add("btn-cancel-booking");
            cancelButton.setMinWidth(Region.USE_PREF_SIZE);
            cancelButton.setOnAction(event -> {
                if (controller.cancelBooking(booking)) {
                    refreshBookings();
                }
            });
            actions.getChildren().add(cancelButton);
        }
        card.getChildren().addAll(bookingBox, routeBox, departure, status, spacer, total, actions);
        return card;
    }
}
