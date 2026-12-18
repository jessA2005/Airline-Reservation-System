package com.airline.ui.passenger;

import com.airline.booking.*;
import com.airline.flight.*;
import com.airline.system.*;
import com.airline.user.*;
import java.time.format.*;
import java.util.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SelectSeatView {

    private final Passenger passenger;
    private final AirlineSystem system;
    private final Flight flight;
    private final Button btnSearch;
    private final Button btnBookings;

    public SelectSeatView(Passenger passenger, AirlineSystem system, Flight flight,
                           Button btnSearch, Button btnBookings) {
        this.passenger = passenger;
        this.system = system;
        this.flight = flight;
        this.btnSearch = btnSearch;
        this.btnBookings = btnBookings;
    }

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        Button backButton = new Button("← Back to flights");
        backButton.getStyleClass().add("back-link");
        backButton.setOnAction(e -> btnSearch.fire());

        Label titleLabel = new Label("Choose your seat");
        titleLabel.getStyleClass().add("hello-title");

        String subtitleText = flight.getFlightId() + " · "
                + flight.getOrigin().getCity() + " to " + flight.getDestination().getCity()
                + " · " + formatDeparture(flight);
        Label subtitleLabel = new Label(subtitleText);
        subtitleLabel.getStyleClass().add("page-subtitle");

        VBox headerBox = new VBox(4);
        headerBox.getChildren().addAll(titleLabel, subtitleLabel);

        VBox card = new VBox(22);
        card.getStyleClass().add("profile-card");
        card.setMaxWidth(760);

        double baseFare = flight.calculatePrice();
        double economyFare = baseFare * SeatClass.ECONOMY.getPriceMultiplier();
        double businessFare = baseFare * SeatClass.BUSINESS.getPriceMultiplier();
        double firstFare = baseFare * SeatClass.FIRST_CLASS.getPriceMultiplier();

        // Step 1: Choose a cabin
        Label step1Label = new Label("1. Choose a cabin");
        step1Label.getStyleClass().add("detail-label");

        Label economyBadge = createSelectedBadge();
        VBox economyCard = createCabinCard("Economy", economyFare, "Standard seat", economyBadge);

        Label businessBadge = createSelectedBadge();
        VBox businessCard = createCabinCard("Business", businessFare, "Extra legroom", businessBadge);

        Label firstBadge = createSelectedBadge();
        VBox firstCard = createCabinCard("First Class", firstFare, "Priority & lounge", firstBadge);

        HBox cabinRow = new HBox(14, economyCard, businessCard, firstCard);
        VBox cabinSection = new VBox(10, step1Label, cabinRow);

        Label step2Label = new Label("2. Choose your seat");
        step2Label.getStyleClass().add("detail-label");

        ComboBox<Seat> seatCombo = new ComboBox<>();
        seatCombo.setPromptText("Select an available seat");
        seatCombo.getStyleClass().add("search-input");
        seatCombo.setMaxWidth(Double.MAX_VALUE);

        List<Seat> allAvailableSeats = system.getSeatManager().getAvailableSeats(flight);
        VBox seatSection = new VBox(10, step2Label, seatCombo);

        // Divider
        Region divider = new Region();
        divider.getStyleClass().add("profile-divider");

        // Footer: Total + Continue button
        Label totalLabel = new Label("Total");
        totalLabel.getStyleClass().add("detail-label");

        Label totalValue = new Label();
        totalValue.getStyleClass().add("cabin-price");

        VBox totalBox = new VBox(2, totalLabel, totalValue);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button continueButton = new Button("Continue to payment");
        continueButton.getStyleClass().add("btn-primary");
        continueButton.setDisable(allAvailableSeats.isEmpty());
        continueButton.setOnAction(e -> confirmBooking(seatCombo.getValue()));

        HBox footerRow = new HBox(16, totalBox, spacer, continueButton);
        footerRow.setAlignment(Pos.CENTER_LEFT);

        // Cabin click events
        List<VBox> allCards = List.of(economyCard, businessCard, firstCard);
        List<Label> allBadges = List.of(economyBadge, businessBadge, firstBadge);

        economyCard.setOnMouseClicked(e -> selectCabin(SeatClass.ECONOMY, economyCard, economyBadge,
                allCards, allBadges, allAvailableSeats, seatCombo, totalValue, continueButton));
        businessCard.setOnMouseClicked(e -> selectCabin(SeatClass.BUSINESS, businessCard, businessBadge,
                allCards, allBadges, allAvailableSeats, seatCombo, totalValue, continueButton));
        firstCard.setOnMouseClicked(e -> selectCabin(SeatClass.FIRST_CLASS, firstCard, firstBadge,
                allCards, allBadges, allAvailableSeats, seatCombo, totalValue, continueButton));

        // Default selection
        selectCabin(SeatClass.ECONOMY, economyCard, economyBadge,
                allCards, allBadges, allAvailableSeats, seatCombo, totalValue, continueButton);

        card.getChildren().addAll(cabinSection, seatSection, divider, footerRow);
        contentPanel.getChildren().addAll(backButton, headerBox, card);
        return contentPanel;
    }

    private Label createSelectedBadge() {
        Label badge = new Label("✓ Selected");
        badge.getStyleClass().add("selected-badge");
        badge.setVisible(false);
        return badge;
    }

    private VBox createCabinCard(String name, double price, String description, Label badge) {
        VBox card = new VBox(6);
        card.getStyleClass().add("cabin-card");
        card.setPrefWidth(180);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label lblName = new Label(name);
        lblName.getStyleClass().add("cabin-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(lblName, spacer, badge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label lblPrice = new Label(String.format(Locale.US, "$%.2f", price));
        lblPrice.getStyleClass().add("cabin-price");

        Label lblDesc = new Label(description);
        lblDesc.getStyleClass().add("cabin-desc");

        card.getChildren().addAll(topRow, lblPrice, lblDesc);
        return card;
    }

    private void selectCabin(SeatClass seatClass, VBox activeCard, Label activeBadge,
                             List<VBox> allCards, List<Label> allBadges,
                             List<Seat> allAvailableSeats, ComboBox<Seat> seatCombo,
                             Label totalValue, Button continueButton) {
        for (VBox c : allCards) {
            c.getStyleClass().remove("cabin-card-selected");
        }
        for (Label b : allBadges) {
            b.setVisible(false);
        }

        activeCard.getStyleClass().add("cabin-card-selected");
        activeBadge.setVisible(true);
        double price = flight.calculatePrice() * seatClass.getPriceMultiplier();
        totalValue.setText(String.format(Locale.US, "$%.2f", price));

        List<Seat> filtered = new ArrayList<>();
        for (Seat seat : allAvailableSeats) {
            if (seat.getSeatClass() == seatClass) {
                filtered.add(seat);
            }
        }
        seatCombo.getItems().setAll(filtered);
        if (filtered.isEmpty()) {
            seatCombo.setValue(null);
            seatCombo.setPromptText("No seats available in this cabin");
            continueButton.setDisable(true);
        } else {
            seatCombo.setPromptText("Select an available seat");
            seatCombo.setValue(filtered.get(0));
            continueButton.setDisable(false);
        }
    }

    private String formatDeparture(Flight flight) {
        if (flight.getDepartureTime() == null) {
            return "Schedule unavailable";
        }
        return flight.getDepartureTime().format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"));
    }

    private void confirmBooking(Seat selectedSeat) {
        if (selectedSeat == null) {
            new Alert(Alert.AlertType.INFORMATION, "Please select a seat first.").showAndWait();
            return;
        }
        try {
            var booking = system.bookSeat(passenger, flight, selectedSeat.getSeatNumber());
            new Alert(Alert.AlertType.INFORMATION,
                    "Seat reserved. Booking " + booking.getBookingId()
                    + " is pending payment. Open My bookings to pay and receive your ticket.")
                    .showAndWait();
            btnBookings.fire();
        } catch (Exception exception) {
            new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait();
        }
    }
}