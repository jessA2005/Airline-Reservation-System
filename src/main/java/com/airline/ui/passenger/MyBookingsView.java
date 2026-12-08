package com.airline.ui.passenger;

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

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerText = new VBox(4);
        Label titleLabel = new Label("My bookings");
        titleLabel.getStyleClass().add("hello-title");

        Label subtitleLabel = new Label("View tickets or cancel a trip for a full refund.");
        subtitleLabel.getStyleClass().add("page-subtitle");
        headerText.getChildren().addAll(titleLabel, subtitleLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button btnBookFlight = new Button("Book a flight");
        btnBookFlight.getStyleClass().add("btn-primary");
        btnBookFlight.setMinWidth(Region.USE_PREF_SIZE);

        headerRow.getChildren().addAll(headerText, headerSpacer, btnBookFlight);

        HBox statsRow = new HBox(16);
        statsRow.getChildren().addAll(
            createStatCard("ACTIVE BOOKINGS", "1"),
            createStatCard("CANCELLED", "0"),
            createStatCard("TOTAL SPENT", "$97.00")
        );

        HBox listHeader = new HBox();
        listHeader.setAlignment(Pos.CENTER_LEFT);

        Label tripsLabel = new Label("Your trips");
        tripsLabel.getStyleClass().add("section-title");

        Region listSpacer = new Region();
        HBox.setHgrow(listSpacer, Priority.ALWAYS);

        Label countLabel = new Label("1 booking");
        countLabel.getStyleClass().add("section-count");

        listHeader.getChildren().addAll(tripsLabel, listSpacer, countLabel);

        VBox bookingsList = new VBox(12);
        bookingsList.setPadding(new Insets(4, 4, 12, 4));

        bookingsList.getChildren().addAll(
            createBookingCard("BK-1001", "NA101", "CAI -> HRG", "12A · Economy", "Wed 9 Dec, 08:30", "$97.00", true)
        );

        ScrollPane scrollPane = new ScrollPane(bookingsList);
        scrollPane.getStyleClass().add("flight-scroll");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        contentPanel.getChildren().addAll(headerRow, statsRow, listHeader, scrollPane);
        return contentPanel;
    }

    private VBox createStatCard(String title, String value) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(180);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-label");

        Label lblValue = new Label(value);
        lblValue.getStyleClass().add("stat-value");

        card.getChildren().addAll(lblTitle, lblValue);
        return card;
    }

    private HBox createBookingCard(String bookingId, String flightNo, String route, String seat,
                                   String departure, String total, boolean isConfirmed) {
        HBox card = new HBox(20);
        card.getStyleClass().add("flight-card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox bookingBox = new VBox(2);
        bookingBox.setPrefWidth(95);
        Label lblBooking = new Label(bookingId);
        lblBooking.getStyleClass().add("flight-main-text");
        Label lblFlight = new Label(flightNo);
        lblFlight.getStyleClass().add("flight-sub-text");
        bookingBox.getChildren().addAll(lblBooking, lblFlight);

        VBox routeBox = new VBox(2);
        routeBox.setPrefWidth(135);
        Label lblRoute = new Label(route);
        lblRoute.getStyleClass().add("flight-main-text");
        Label lblSeat = new Label(seat);
        lblSeat.getStyleClass().add("flight-sub-text");
        routeBox.getChildren().addAll(lblRoute, lblSeat);

        Label lblDeparture = new Label(departure);
        lblDeparture.getStyleClass().add("flight-meta");
        lblDeparture.setPrefWidth(135);

        Label lblStatus = new Label(isConfirmed ? "Confirmed" : "Cancelled");
        lblStatus.getStyleClass().add(isConfirmed ? "badge-confirmed" : "badge-cancelled");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblPrice = new Label(total);
        lblPrice.getStyleClass().add("flight-price");

        Button btnViewTicket = new Button("View ticket");
        btnViewTicket.getStyleClass().add("btn-select-seat");
        btnViewTicket.setMinWidth(Region.USE_PREF_SIZE);

        Button btnCancel = new Button("Cancel");
        btnCancel.getStyleClass().add("btn-cancel-booking");
        btnCancel.setMinWidth(Region.USE_PREF_SIZE);
        btnCancel.setDisable(!isConfirmed);

        HBox actionsBox = new HBox(8, btnViewTicket, btnCancel);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(bookingBox, routeBox, lblDeparture, lblStatus, spacer, lblPrice, actionsBox);
        return card;
    }
}