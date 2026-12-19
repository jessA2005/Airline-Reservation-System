package com.airline.ui.passenger;

import com.airline.booking.*;
import com.airline.flight.*;
import com.airline.system.*;
import com.airline.ui.controller.PassengerController;
import com.airline.ui.controller.SelectSeatController;
import com.airline.user.*;
import java.time.format.*;
import java.util.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class SelectSeatView {

    private final Flight flight;
    private final SelectSeatController controller;

    public SelectSeatView(Passenger passenger, AirlineSystem system, Flight flight,
            PassengerController passengerController) {
        this.flight = flight;
        this.controller = new SelectSeatController(passenger, system, flight, passengerController);
    }

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        Button backButton = new Button("← Back to flights");
        backButton.getStyleClass().add("back-link");
        backButton.setOnAction(e -> controller.onBackClicked());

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

        double discount = controller.getDiscountRate();
        boolean hasDiscount = discount > 0;

        Label step1Label = new Label("1. Choose a cabin");
        step1Label.getStyleClass().add("detail-label");

        Label economyBadge = createSelectedBadge();
        VBox economyCard = createCabinCard("Economy",
                controller.calculateOriginalCabinPrice(SeatClass.ECONOMY),
                controller.calculateCabinPrice(SeatClass.ECONOMY),
                hasDiscount, "Standard seat", economyBadge);

        Label businessBadge = createSelectedBadge();
        VBox businessCard = createCabinCard("Business",
                controller.calculateOriginalCabinPrice(SeatClass.BUSINESS),
                controller.calculateCabinPrice(SeatClass.BUSINESS),
                hasDiscount, "Extra legroom", businessBadge);

        Label firstBadge = createSelectedBadge();
        VBox firstCard = createCabinCard("First Class",
                controller.calculateOriginalCabinPrice(SeatClass.FIRST_CLASS),
                controller.calculateCabinPrice(SeatClass.FIRST_CLASS),
                hasDiscount, "Priority & lounge", firstBadge);

        HBox cabinRow = new HBox(14, economyCard, businessCard, firstCard);
        VBox cabinSection = new VBox(10, step1Label, cabinRow);

        Label step2Label = new Label("2. Choose your seat");
        step2Label.getStyleClass().add("detail-label");

        ComboBox<Seat> seatCombo = new ComboBox<>();
        seatCombo.setPromptText("Select an available seat");
        seatCombo.getStyleClass().add("search-input");
        seatCombo.setMaxWidth(Double.MAX_VALUE);

        VBox seatSection = new VBox(10, step2Label, seatCombo);

        Region divider = new Region();
        divider.getStyleClass().add("profile-divider");

        String totalTitle = hasDiscount
                ? "Total (" + (int) Math.round(discount * 100) + "% off)"
                : "Total";
        Label totalLabel = new Label(totalTitle);
        totalLabel.getStyleClass().add("detail-label");

        Text originalTotalValue = new Text();
        originalTotalValue.getStyleClass().add("cabin-price-original");
        originalTotalValue.setStrikethrough(true);
        originalTotalValue.setVisible(hasDiscount);
        originalTotalValue.setManaged(hasDiscount);

        Label totalValue = new Label();
        totalValue.getStyleClass().add("cabin-price");

        HBox totalPriceRow = new HBox(8, originalTotalValue, totalValue);
        totalPriceRow.setAlignment(Pos.BASELINE_LEFT);

        VBox totalBox = new VBox(2, totalLabel, totalPriceRow);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button continueButton = new Button("Continue to payment");
        continueButton.getStyleClass().add("btn-primary");
        continueButton.setOnAction(e -> controller.onConfirmBookingClicked(seatCombo.getValue()));

        HBox footerRow = new HBox(16, totalBox, spacer, continueButton);
        footerRow.setAlignment(Pos.CENTER_LEFT);

        List<VBox> allCards = List.of(economyCard, businessCard, firstCard);
        List<Label> allBadges = List.of(economyBadge, businessBadge, firstBadge);

        economyCard.setOnMouseClicked(e -> selectCabin(SeatClass.ECONOMY, economyCard, economyBadge,
                allCards, allBadges, seatCombo, originalTotalValue, totalValue, continueButton));
        businessCard.setOnMouseClicked(e -> selectCabin(SeatClass.BUSINESS, businessCard, businessBadge,
                allCards, allBadges, seatCombo, originalTotalValue, totalValue, continueButton));
        firstCard.setOnMouseClicked(e -> selectCabin(SeatClass.FIRST_CLASS, firstCard, firstBadge,
                allCards, allBadges, seatCombo, originalTotalValue, totalValue, continueButton));

        selectCabin(SeatClass.ECONOMY, economyCard, economyBadge,
                allCards, allBadges, seatCombo, originalTotalValue, totalValue, continueButton);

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

    private VBox createCabinCard(String name, double originalPrice, double finalPrice,
            boolean hasDiscount, String description, Label badge) {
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

        Label lblPrice = new Label(String.format(Locale.US, "$%.2f", finalPrice));
        lblPrice.getStyleClass().add("cabin-price");

        HBox priceRow = new HBox(8);
        priceRow.setAlignment(Pos.BASELINE_LEFT);
        if (hasDiscount) {
            Text lblOriginal = new Text(String.format(Locale.US, "$%.2f", originalPrice));
            lblOriginal.getStyleClass().add("cabin-price-original");
            lblOriginal.setStrikethrough(true);
            priceRow.getChildren().addAll(lblOriginal, lblPrice);
        } else {
            priceRow.getChildren().add(lblPrice);
        }

        Label lblDesc = new Label(description);
        lblDesc.getStyleClass().add("cabin-desc");

        card.getChildren().addAll(topRow, priceRow, lblDesc);
        return card;
    }

    private void selectCabin(SeatClass seatClass, VBox activeCard, Label activeBadge,
            List<VBox> allCards, List<Label> allBadges,
            ComboBox<Seat> seatCombo, Text originalTotalValue, Label totalValue, Button continueButton) {
        for (VBox c : allCards) {
            c.getStyleClass().remove("cabin-card-selected");
        }
        for (Label b : allBadges) {
            b.setVisible(false);
        }

        activeCard.getStyleClass().add("cabin-card-selected");
        activeBadge.setVisible(true);
        double originalPrice = controller.calculateOriginalCabinPrice(seatClass);
        double price = controller.calculateCabinPrice(seatClass);
        originalTotalValue.setText(String.format(Locale.US, "$%.2f", originalPrice));
        totalValue.setText(String.format(Locale.US, "$%.2f", price));

        List<Seat> filtered = controller.getAvailableSeatsForCabin(seatClass);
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
}